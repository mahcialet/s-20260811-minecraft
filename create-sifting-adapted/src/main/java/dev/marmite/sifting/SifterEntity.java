package dev.marmite.sifting;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

final class SifterEntity extends KineticBlockEntity {
    private final Inventory inventory = new Inventory();
    private ResourceKey<Recipe<?>> activeRecipe;
    private float progress;

    SifterEntity(BlockPos pos, BlockState state) {
        super(state.is(SiftingMod.BRASS.get()) ? SiftingMod.BRASS_ENTITY.get() : SiftingMod.SIFTER_ENTITY.get(), pos, state);
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        if (getBlockState().is(SiftingMod.BRASS.get())) {
            behaviours.add(new FilteringBehaviour(this, new ValueBoxTransform.Sided() {
                @Override protected boolean isSideActive(BlockState state, Direction side) {
                    return side.getAxis().isHorizontal();
                }

                @Override protected Vec3 getSouthLocation() {
                    return new Vec3(0.5, 13 / 16.0, 15.5 / 16.0);
                }
            }).forRecipes());
        }
    }

    ItemStack meshForRender() { return inventory.item(1); }

    ItemStack inputForRender() { return inventory.item(0); }

    ItemStacksResourceHandler automation() { return inventory; }

    private final class Inventory extends ItemStacksResourceHandler {
        Inventory() { super(18); }

        @Override public boolean isValid(int slot, ItemResource resource) {
            return slot == 0 && !item(1).isEmpty();
        }

        @Override public int insert(int slot, ItemResource resource, int amount, TransactionContext transaction) {
            return isValid(slot, resource) ? super.insert(slot, resource, amount, transaction) : 0;
        }

        @Override public int extract(int slot, ItemResource resource, int amount, TransactionContext transaction) {
            return slot >= 2 ? super.extract(slot, resource, amount, transaction) : 0;
        }

        @Override protected void onContentsChanged(int slot, ItemStack previous) {
            setChanged();
            sendData();
        }

        ItemStack item(int slot) { return stacks.get(slot); }

        ItemStack replace(int slot, ItemStack stack) { return stacks.set(slot, stack); }

        NonNullList<ItemStack> contents() { return stacks; }

        void load(List<ItemStack> items) {
            NonNullList<ItemStack> loaded = NonNullList.withSize(Math.max(18, items.size()), ItemStack.EMPTY);
            for (int slot = 0; slot < items.size(); slot++) {
                loaded.set(slot, items.get(slot));
            }
            setStacks(loaded);
        }
    }

    InteractionResult insert(Player player, ItemStack stack) {
        boolean mesh = stack.getItem() instanceof MeshItem;
        if (stack.getItem() instanceof MeshItem meshItem && meshItem.advanced
                && !getBlockState().is(SiftingMod.BRASS.get())) {
            return InteractionResult.FAIL;
        }
        if (!mesh && inventory.item(1).isEmpty()) {
            return InteractionResult.PASS;
        }
        int slot = mesh ? 1 : 0;
        ItemStack existing = inventory.item(slot);
        if (!existing.isEmpty() && (mesh || !ItemStack.isSameItemSameComponents(existing, stack)
                || existing.getCount() >= existing.getMaxStackSize())) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel) {
            int count = mesh ? 1 : Math.min(stack.getCount(), stack.getMaxStackSize() - existing.getCount());
            inventory.replace(slot, stack.copyWithCount(existing.getCount() + count));
            stack.consume(count, player);
            setChanged();
            sendData();
        }
        return InteractionResult.SUCCESS;
    }

    InteractionResult take(Player player) {
        if (level instanceof ServerLevel) {
            boolean removedOutput = false;
            for (int slot = 2; slot < inventory.size(); slot++) {
                ItemStack stack = inventory.replace(slot, ItemStack.EMPTY);
                if (!stack.isEmpty()) {
                    removedOutput = true;
                    player.getInventory().placeItemBackInInventory(stack);
                }
            }
            if (!removedOutput) {
                ItemStack material = inventory.replace(0, ItemStack.EMPTY);
                if (!material.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(material);
                } else if (player.isShiftKeyDown()) {
                    player.getInventory().placeItemBackInInventory(inventory.replace(1, ItemStack.EMPTY));
                }
            }
            setChanged();
            sendData();
        }
        return InteractionResult.SUCCESS;
    }

    @Override public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        ItemStack material = inventory.item(0);
        ItemStack mesh = inventory.item(1);
        var input = new SiftingRecipe.Input(material, mesh, getBlockState().getValue(BlockStateProperties.WATERLOGGED),
            getBlockState().is(SiftingMod.BRASS.get()));
        var match = material.isEmpty() || mesh.isEmpty() ? null
            : server.recipeAccess().getRecipeFor(SiftingMod.SIFTING.get(), input, server).orElse(null);
        ResourceKey<Recipe<?>> key = match == null ? null : match.id();
        if (!java.util.Objects.equals(activeRecipe, key)) {
            activeRecipe = key;
            progress = 0;
            setChanged();
        }
        if (match == null || getSpeed() == 0 || (getBlockState().is(SiftingMod.BRASS.get())
                && server.hasNeighborSignal(worldPosition))) {
            return;
        }

        SiftingRecipe recipe = match.value();
        FilteringBehaviour filter = getBehaviour(FilteringBehaviour.TYPE);
        if (filter != null && !filter.getFilter().isEmpty()
                && recipe.results().stream().noneMatch(result -> filter.test(result.stack().create()))) {
            return;
        }
        int requested = Math.min(material.getCount(), getBlockState().is(SiftingMod.BRASS.get()) ? 8 : 1);
        int batch = fittingBatch(recipe.results(), requested);
        if (batch == 0) {
            return;
        }
        progress += Math.abs(getSpeed());
        setChanged();
        if (progress >= recipe.processingTime()) {
            for (int item = 0; item < batch; item++) {
                for (ItemStack stack : recipe.roll(server.getRandom())) {
                    addOutput(inventory.contents(), stack);
                }
            }
            inventory.replace(0, material.copyWithCount(material.getCount() - batch));
            progress = 0;
            setChanged();
            sendData();
        }
    }

    private int fittingBatch(List<SiftingRecipe.Result> results, int requested) {
        NonNullList<ItemStack> copy = inventory.copyToList();
        for (int batch = 0; batch < requested; batch++) {
            for (SiftingRecipe.Result result : results) {
                if (result.chance() > 0 && !addOutput(copy, result.stack().create())) {
                    return batch;
                }
            }
        }
        return requested;
    }

    private static boolean addOutput(List<ItemStack> target, ItemStack stack) {
        int remaining = stack.getCount();
        for (int slot = 2; slot < target.size() && remaining > 0; slot++) {
            ItemStack existing = target.get(slot);
            if (existing.isEmpty() || ItemStack.isSameItemSameComponents(existing, stack)) {
                int added = Math.min(remaining, stack.getMaxStackSize() - existing.getCount());
                target.set(slot, stack.copyWithCount(existing.getCount() + added));
                remaining -= added;
            }
        }
        return remaining == 0;
    }

    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) {
            Containers.dropContents(server, pos, inventory.contents());
            inventory.contents().clear();
        }
    }

    @Override protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        tag.store("Inventory", ItemStack.OPTIONAL_CODEC.listOf(), ops, inventory.contents());
        tag.storeNullable("ActiveRecipe", Recipe.KEY_CODEC, ops, activeRecipe);
        tag.putFloat("Progress", progress);
    }

    @Override protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        inventory.load(tag.read("Inventory", ItemStack.OPTIONAL_CODEC.listOf(), ops)
            .orElseGet(() -> readLegacyInventory(tag, ops)));
        activeRecipe = tag.read("ActiveRecipe", Recipe.KEY_CODEC, ops).orElse(null);
        progress = tag.getFloatOr("Progress", 0);
    }
    private static List<ItemStack> readLegacyInventory(CompoundTag tag, RegistryOps<Tag> ops) {
        List<ItemStack> items = new java.util.ArrayList<>(List.of(ItemStack.EMPTY, ItemStack.EMPTY));
        for (String name : List.of("InputInventory", "MeshInventory", "OutputInventory")) {
            for (Tag entry : tag.getCompoundOrEmpty(name).getListOrEmpty("Items")) {
                if (entry instanceof CompoundTag stackTag) {
                    ItemStack.CODEC.parse(ops, stackTag).resultOrPartial(message ->
                        com.mojang.logging.LogUtils.getLogger().warn("Cannot migrate Sifter slot {}: {}", name, message))
                        .ifPresent(stack -> {
                            switch (name) {
                                case "InputInventory" -> items.set(0, stack);
                                case "MeshInventory" -> items.set(1, stack);
                                default -> items.add(stack);
                            }
                        });
                }
            }
        }
        return items;
    }

}
