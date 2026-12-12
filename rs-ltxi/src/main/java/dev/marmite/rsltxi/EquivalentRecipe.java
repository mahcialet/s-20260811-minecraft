package dev.marmite.rsltxi;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Diagnostic-only custom serializer and assemble implementation, unrelated to LTXI recipes. */
public record EquivalentRecipe(ItemStackTemplate result) implements CraftingRecipe {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "rs_ltxi_diagnostics");
    public static final java.util.function.Supplier<RecipeSerializer<EquivalentRecipe>> SERIALIZER = SERIALIZERS.register("equivalent", () -> new RecipeSerializer<>(ItemStackTemplate.CODEC.fieldOf("result").xmap(EquivalentRecipe::new, EquivalentRecipe::result), ItemStackTemplate.STREAM_CODEC.map(EquivalentRecipe::new, EquivalentRecipe::result)));
    public boolean matches(CraftingInput input, Level level) { return input.size() == 1 && input.getItem(0).is(Items.STICK); }
    public ItemStack assemble(CraftingInput input) { return result.create(); }
    public boolean showNotification() { return false; }
    public String group() { return ""; }
    public RecipeSerializer<EquivalentRecipe> getSerializer() { return SERIALIZER.get(); }
    public CraftingBookCategory category() { return CraftingBookCategory.MISC; }
    public PlacementInfo placementInfo() { return PlacementInfo.create(Ingredient.of(Items.STICK)); }
}
