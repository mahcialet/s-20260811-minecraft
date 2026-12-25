package dev.marmite.sifting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

record SiftingRecipe(Ingredient input, ItemStackTemplate mesh, int processingTime,
                     boolean waterlogged, boolean advancedSifter, List<Result> results) implements Recipe<SiftingRecipe.Input> {
    record Input(ItemStack material, ItemStack mesh, boolean waterlogged, boolean brass) implements RecipeInput {
        @Override public ItemStack getItem(int slot) {
            return switch (slot) {
                case 0 -> material;
                case 1 -> mesh;
                default -> throw new IndexOutOfBoundsException(slot);
            };
        }
        @Override public int size() { return 2; }
    }

    record Result(ItemStackTemplate stack, float chance) {
        static final MapCodec<Result> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStackTemplate.MAP_CODEC.forGetter(Result::stack),
            Codec.floatRange(0, 1).optionalFieldOf("chance", 1F).forGetter(Result::chance)
        ).apply(instance, Result::new));
    }

    static final MapCodec<SiftingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Ingredient.CODEC.fieldOf("input").forGetter(SiftingRecipe::input),
        ItemStackTemplate.CODEC.fieldOf("mesh").forGetter(SiftingRecipe::mesh),
        Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("processingTime", 500).forGetter(SiftingRecipe::processingTime),
        Codec.BOOL.optionalFieldOf("waterlogged", false).forGetter(SiftingRecipe::waterlogged),
        Codec.BOOL.optionalFieldOf("advancedSifter", false).forGetter(SiftingRecipe::advancedSifter),
        Result.CODEC.codec().listOf(1, 64).fieldOf("results").forGetter(SiftingRecipe::results)
    ).apply(instance, SiftingRecipe::new));

    static RecipeSerializer<SiftingRecipe> serializer() {
        return new RecipeSerializer<>(CODEC, ByteBufCodecs.fromCodecWithRegistriesTrusted(CODEC.codec()));
    }

    @Override public boolean matches(Input items, Level level) {
        return waterlogged == items.waterlogged() && (!advancedSifter || items.brass())
            && (!(items.mesh().getItem() instanceof MeshItem meshItem) || !meshItem.advanced || items.brass())
            && input.test(items.material())
            && items.mesh().is(mesh.item());
    }

    List<ItemStack> roll(RandomSource random) {
        return results.stream().filter(result -> random.nextFloat() < result.chance())
            .map(result -> result.stack().create()).toList();
    }

    @Override public ItemStack assemble(Input items) { return results.getFirst().stack().create(); }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return ""; }
    @Override public RecipeSerializer<SiftingRecipe> getSerializer() { return SiftingMod.SERIALIZER.get(); }
    @Override public RecipeType<SiftingRecipe> getType() { return SiftingMod.SIFTING.get(); }
    @Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
}
