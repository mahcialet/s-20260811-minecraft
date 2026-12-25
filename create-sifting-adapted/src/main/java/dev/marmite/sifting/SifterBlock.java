package dev.marmite.sifting;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.util.RandomSource;

final class SifterBlock extends KineticBlock implements IBE<SifterEntity>, SimpleWaterloggedBlock, ICogWheel {
    SifterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false)
            .setValue(BlockStateProperties.POWERED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.WATERLOGGED, BlockStateProperties.POWERED);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,
            context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER));
    }

    @Override protected FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks,
            BlockPos pos, Direction direction, BlockPos neighbor, BlockState adjacent, RandomSource random) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, ticks, pos, direction, neighbor, adjacent, random);
    }

    @Override public Direction.Axis getRotationAxis(BlockState state) { return Direction.Axis.Y; }

    @Override public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction side) {
        return side == Direction.DOWN;
    }

    @Override public boolean isSmallCog() { return true; }

    @Override public boolean isDedicatedCogWheel() { return false; }

    @Override public void updateEntityMovementAfterFallOn(BlockGetter world, Entity entity) {
        super.updateEntityMovementAfterFallOn(world, entity);
        if (!(entity.level() instanceof ServerLevel) || !(entity instanceof ItemEntity item) || !item.isAlive()) {
            return;
        }
        SifterEntity sifter = getBlockEntity(world, item.blockPosition());
        if (sifter == null) {
            sifter = getBlockEntity(world, item.blockPosition().below());
        }
        if (sifter != null) {
            try (var transaction = Transaction.openRoot()) {
                ItemStack stack = item.getItem();
                int inserted = sifter.automation().insert(0, ItemResource.of(stack), stack.getCount(), transaction);
                if (inserted > 0) {
                    transaction.commit();
                    if (inserted == stack.getCount()) {
                        item.discard();
                    } else {
                        item.setItem(stack.copyWithCount(stack.getCount() - inserted));
                    }
                }
            }
        }
    }

    @Override public Class<SifterEntity> getBlockEntityClass() { return SifterEntity.class; }

    @Override public BlockEntityType<? extends SifterEntity> getBlockEntityType() {
        return this == SiftingMod.BRASS.get() ? SiftingMod.BRASS_ENTITY.get() : SiftingMod.SIFTER_ENTITY.get();
    }

    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.isEmpty()) {
            return onBlockEntityUse(level, pos, entity -> entity.insert(player, stack));
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        return onBlockEntityUse(level, pos, entity -> entity.take(player));
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
            Orientation orientation, boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, orientation, moved);
        if (level instanceof ServerLevel && state.is(SiftingMod.BRASS.get())) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(BlockStateProperties.POWERED)) {
                level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), Block.UPDATE_CLIENTS);
            }
        }
    }
}
