package dev.marmite.sifting;

import java.text.NumberFormat;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;

@JeiPlugin
public final class SiftingJeiPlugin implements IModPlugin {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(SiftingMod.ID, "sifting");
    private static final class RegisteredType {
        private static final IRecipeType<RecipeHolder<SiftingRecipe>> INSTANCE = IRecipeType.create(SiftingMod.SIFTING.get());
    }

    @Override public Identifier getPluginUid() { return ID; }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        var icon = registration.getJeiHelpers().getGuiHelper().createDrawableItemStack(SiftingMod.SIFTER.get().asItem().getDefaultInstance());
        int maxOutputs = ClientSiftingRecipes.recipes.stream()
            .mapToInt(holder -> holder.value().results().size()).max().orElse(1);
        registration.addRecipeCategories(new Category(icon, maxOutputs));
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(RegisteredType.INSTANCE, ClientSiftingRecipes.recipes);
        com.mojang.logging.LogUtils.getLogger().info("Registered {} Sifting recipes in JEI", ClientSiftingRecipes.recipes.size());
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(RegisteredType.INSTANCE, SiftingMod.SIFTER.get(), SiftingMod.BRASS.get());
    }

    private record Category(IDrawable icon, int maxOutputs) implements IRecipeCategory<RecipeHolder<SiftingRecipe>> {
        private static final int OUTPUT_COLUMNS = 10;
        private static final int SLOT_SIZE = 16;
        private static final int OUTPUT_TOP = 42;

        @Override public IRecipeType<RecipeHolder<SiftingRecipe>> getRecipeType() { return RegisteredType.INSTANCE; }
        @Override public Component getTitle() { return Component.translatable("jei.createsifter.sifting"); }
        @Override public int getWidth() { return OUTPUT_COLUMNS * SLOT_SIZE; }
        @Override public int getHeight() { return OUTPUT_TOP + Math.ceilDiv(maxOutputs, OUTPUT_COLUMNS) * SLOT_SIZE; }
        @Override public IDrawable getIcon() { return icon; }

        @Override public Identifier getIdentifier(RecipeHolder<SiftingRecipe> holder) {
            return holder.id().identifier();
        }

        @Override public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SiftingRecipe> holder, IFocusGroup focuses) {
            SiftingRecipe recipe = holder.value();
            builder.addInputSlot(2, 2).setStandardSlotBackground().add(recipe.input());
            builder.addInputSlot(22, 2).setStandardSlotBackground().add(recipe.mesh());
            for (int index = 0; index < recipe.results().size(); index++) {
                SiftingRecipe.Result result = recipe.results().get(index);
                builder.addOutputSlot(index % OUTPUT_COLUMNS * SLOT_SIZE, OUTPUT_TOP + index / OUTPUT_COLUMNS * SLOT_SIZE)
                    .add(result.stack()).addRichTooltipCallback((slot, tooltip) -> {
                        NumberFormat percent = NumberFormat.getPercentInstance();
                        percent.setMaximumFractionDigits(3);
                        tooltip.add(Component.translatable("jei.createsifter.chance", percent.format(result.chance())));
                    });
            }
        }

        @Override public void draw(RecipeHolder<SiftingRecipe> holder, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
                double mouseX, double mouseY) {
            SiftingRecipe recipe = holder.value();
            var font = Minecraft.getInstance().font;
            int color = 0xFF404040;
            if (recipe.waterlogged()) {
                graphics.text(font, Component.translatable("jei.createsifter.waterlogged"), 44, 2, color, false);
            }
            if (recipe.advancedSifter() || recipe.mesh().item().value() instanceof MeshItem mesh && mesh.advanced) {
                graphics.text(font, Component.translatable("jei.createsifter.brass_required"), 44, 12, color, false);
            }
            graphics.text(font, Component.translatable("jei.createsifter.results"), 2, 30, color, false);
        }
    }
}
