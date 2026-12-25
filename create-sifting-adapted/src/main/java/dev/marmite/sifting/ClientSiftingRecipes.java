package dev.marmite.sifting;

import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

@EventBusSubscriber(modid = SiftingMod.ID, value = Dist.CLIENT)
public final class ClientSiftingRecipes {
    static List<RecipeHolder<SiftingRecipe>> recipes = List.of();

    @SubscribeEvent
    public static void receive(RecipesReceivedEvent event) {
        if (!event.getRecipeTypes().contains(SiftingMod.SIFTING.get())) {
            return;
        }
        recipes = List.copyOf(event.getRecipeMap().byType(SiftingMod.SIFTING.get()));
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        recipes = List.of();
    }
}
