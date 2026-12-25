package dev.marmite.sifting;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

final class MeshItem extends Item {
    final boolean advanced;

    MeshItem(Properties properties, boolean advanced) {
        super(properties);
        this.advanced = advanced;
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (advanced || player.getItemInHand(otherHand(hand)).isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && findRecipe(server, player, hand) == null) {
            return InteractionResult.PASS;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player) || advanced) {
            return stack;
        }
        InteractionHand hand = player.getUsedItemHand();
        SiftingRecipe recipe = findRecipe(server, player, hand);
        if (recipe != null) {
            player.getItemInHand(otherHand(hand)).consume(1, player);
            for (ItemStack output : recipe.roll(server.getRandom())) {
                player.getInventory().placeItemBackInInventory(output);
            }
            stack.hurtAndBreak(1, player, hand);
        }
        return stack;
    }

    private static SiftingRecipe findRecipe(ServerLevel level, Player player, InteractionHand hand) {
        var input = new SiftingRecipe.Input(player.getItemInHand(otherHand(hand)), player.getItemInHand(hand),
            level.getFluidState(player.blockPosition()).is(FluidTags.WATER), false);
        return level.recipeAccess().getRecipeFor(SiftingMod.SIFTING.get(), input, level)
            .map(holder -> holder.value()).orElse(null);
    }

    private static InteractionHand otherHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    @Override public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.EAT; }

    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return 32; }

}
