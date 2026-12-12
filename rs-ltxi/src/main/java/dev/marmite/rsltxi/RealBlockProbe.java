package dev.marmite.rsltxi;

import com.refinedmods.refinedstorage.api.autocrafting.calculation.CancellationToken;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.autocrafting.AutocraftingNetworkComponent;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.autocrafting.*;
import com.refinedmods.refinedstorage.common.autocrafting.autocrafter.AutocrafterBlockEntity;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.*;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.refinedmods.refinedstorage.common.controller.ControllerBlockEntity;
import com.refinedmods.refinedstorage.common.storage.storageblock.StorageBlockBlockEntity;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import java.util.*;

/** Real blocks and normal server ticks in the disposable diagnostic world. No GUI or packets. */
final class RealBlockProbe {
    private final Diagnostics d;
    private final ServerLevel level;
    private final BlockPos controllerPos = new BlockPos(8, 100, 8);
    private final BlockPos storagePos = new BlockPos(9, 100, 8);
    private final BlockPos crafterPos = new BlockPos(7, 100, 8);
    private final BlockPos externalPos = new BlockPos(7, 100, 7);
    private AutocrafterBlockEntity crafter;
    private StorageBlockBlockEntity blockStorage;
    private StorageNetworkComponent storage;
    private AutocraftingNetworkComponent crafting;
    private int ticks;
    private String previousTaskStates;
    private CraftingInput gpmInput;
    private CraftingRecipe gpmRecipe;
    private ItemResource gpmOutput;
    RealBlockProbe(Diagnostics diagnostics, ServerLevel serverLevel) { d = diagnostics; level = serverLevel; }
    void setup() {
        level.setChunkForced(0, 0, true);
        for (var pos : List.of(controllerPos, storagePos, crafterPos, externalPos)) level.setBlockAndUpdate(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        place(controllerPos, "refinedstorage:creative_controller");
        place(storagePos, "refinedstorage:1k_storage_block");
        place(crafterPos, "refinedstorage:autocrafter");
        place(externalPos, "minecraft:chest");
        crafter = (AutocrafterBlockEntity)level.getBlockEntity(crafterPos);
        blockStorage = (StorageBlockBlockEntity)level.getBlockEntity(storagePos);
        d.check(crafter != null && blockStorage != null && level.getBlockEntity(controllerPos) instanceof ControllerBlockEntity, "real RS blocks instantiated");
        d.check(crafter.getPatternContainer().isEmpty(), "fresh real Autocrafter pattern inventory is empty");
        d.check(blockStorage.resolve(0).orElseThrow().getAll().isEmpty(), "fresh real 1k storage contains no previous-run items");
    }
    private void place(BlockPos pos, String id) {
        var state = BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)).defaultBlockState();
        d.check(!state.isAir(), "real block ID exists " + id);
        level.setBlockAndUpdate(pos, state);
        d.log.add("REAL_BLOCK " + id + " pos=" + pos.toShortString() + " state=" + state);
    }
    boolean tick() throws Exception {
        ticks++;
        if (ticks == 80) begin();
        if (crafting != null) {
            var states = crafting.getStatuses().stream().map(status -> status.state().name()).toList().toString();
            if (!states.equals(previousTaskStates)) { d.log.add("REAL_TASK_STATES tick=" + ticks + " " + states); previousTaskStates = states; }
        }
        if (ticks == 140) processingToExternalChest();
        if (ticks == 180) { verifyAndExternalCraft(); return true; }
        return false;
    }
    private ItemStack pattern(CraftingInput.Positioned input) {
        var item = PatternGridBlockEntity.createPatternStack(PatternType.CRAFTING);
        item.set(DataComponents.INSTANCE.getCraftingPatternState(), new CraftingPatternState(false, input)); return item;
    }
    private ItemStack stack(String id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id))); }
    private void begin() throws Exception {
        var network = crafter.getNetworkForItem();
        d.check(network != null, "real Autocrafter joined network after 80 server ticks");
        d.check(network == blockStorage.getNetworkForItem(), "real 1k storage and Autocrafter share network");
        storage = network.getComponent(StorageNetworkComponent.class);
        crafting = network.getComponent(AutocraftingNetworkComponent.class);
        d.check(crafting.getStatuses().isEmpty(), "fresh real Autocrafter has no previous-run tasks");
        var controller = (ControllerBlockEntity)level.getBlockEntity(controllerPos);
        d.check(controller.getEnergyStorage().getStored() > 0, "creative controller supplies real network energy");
        d.log.add("REAL_NETWORK_READY tick=" + ticks + " controller=" + level.getBlockState(controllerPos) + " autocrafter=" + level.getBlockState(crafterPos) + " energy=" + controller.getEnergyStorage().getStored());
        var sticksInput = CraftingInput.ofPositioned(1, 2, List.of(new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_PLANKS)));
        var gpmPositioned = CraftingInput.ofPositioned(3, 3, List.of(ItemStack.EMPTY, stack("ltxi:t1_circuit"), ItemStack.EMPTY, stack("ltxi:titanium_gear"), stack("ltxi:empty_upgrade_module"), stack("ltxi:titanium_gear"), ItemStack.EMPTY, stack("ltxi:t1_circuit"), ItemStack.EMPTY));
        gpmInput = gpmPositioned.input();
        gpmRecipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, gpmInput, level).orElseThrow().value();
        gpmOutput = ItemResource.ofItemStack(gpmRecipe.assemble(gpmInput));
        crafter.getPatternContainer().setItem(0, pattern(sticksInput));
        crafter.getPatternContainer().setItem(1, pattern(gpmPositioned));
        d.check(crafting.getPatternsByOutput(gpmOutput).size() == 1, "real Autocrafter advertises GPM1 pattern");
        d.check(storage.insert(new ItemResource(Items.OAK_PLANKS), 2, Action.EXECUTE, Actor.EMPTY) == 2, "real storage accepts control planks");
        for (var item : gpmInput.items()) if (!item.isEmpty()) d.check(storage.insert(ItemResource.ofItemStack(item), 1, Action.EXECUTE, Actor.EMPTY) == 1, "real storage accepts GPM material");
        var control = crafting.startTask(new ItemResource(Items.STICK), 1, Actor.EMPTY, false, CancellationToken.NONE);
        d.check(control.isPresent(), "real Autocrafter accepts vanilla control job");
        int taskCount = crafting.getStatuses().size();
        try { crafting.startTask(gpmOutput, 1, Actor.EMPTY, false, CancellationToken.NONE); throw new AssertionError("real GPM start unexpectedly returned"); }
        catch (StackOverflowError failure) {
            d.check(Arrays.stream(failure.getStackTrace()).anyMatch(frame -> frame.getClassName().endsWith("AutocraftingNetworkComponentImpl") && frame.getMethodName().equals("addTask")), "real GPM fails at network addTask");
            d.log.add("REAL_GPM_START StackOverflowError tick=" + ticks);
        }
        d.check(crafting.getStatuses().size() == taskCount, "real GPM failure adds no task to Autocrafter");
        d.check(storage.get(gpmOutput) == 0, "real GPM job produced no output");
    }
    private void processingToExternalChest() {
        var chest = (net.minecraft.world.Container)level.getBlockEntity(externalPos);
        d.check(chest != null && chest.isEmpty(), "real external chest starts empty at north Autocrafter output");
        d.check(crafting.getStatuses().isEmpty(), "control job finished before external processing test");
        var inputs = new ArrayList<Optional<ProcessingPatternState.ProcessingIngredient>>();
        var before = new HashMap<com.refinedmods.refinedstorage.api.resource.ResourceKey, Long>();
        for (var input : gpmInput.items()) if (!input.isEmpty()) {
            var resource = ItemResource.ofItemStack(input);
            before.put(resource, storage.get(resource));
            inputs.add(Optional.of(new ProcessingPatternState.ProcessingIngredient(new com.refinedmods.refinedstorage.api.resource.ResourceAmount(resource, 1), List.of())));
        }
        var simulated = crafter.insertAll(inputs.stream().flatMap(Optional::stream).map(ProcessingPatternState.ProcessingIngredient::input).toList(), Action.SIMULATE);
        d.check(simulated == com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink.Result.ACCEPTED, "real Autocrafter external sink can insert GPM ingredients into connected chest");
        d.check(chest.isEmpty(), "external sink simulation preserves empty chest");
        var item = PatternGridBlockEntity.createPatternStack(PatternType.PROCESSING);
        item.set(DataComponents.INSTANCE.getProcessingPatternState(), new ProcessingPatternState(inputs, List.of(Optional.of(new com.refinedmods.refinedstorage.api.resource.ResourceAmount(gpmOutput, 1)))));
        crafter.getPatternContainer().setItem(1, item);
        d.check(crafting.getPatternsByOutput(gpmOutput).size() == 1, "real Autocrafter replaces crafting GPM with processing GPM pattern");
        var repository = new com.refinedmods.refinedstorage.api.autocrafting.PatternRepositoryImpl();
        crafting.getPatterns().forEach(pattern -> repository.add(pattern, 0));
        var plan = com.refinedmods.refinedstorage.api.autocrafting.task.TaskPlanCraftingCalculatorListener.calculatePlan(new com.refinedmods.refinedstorage.api.autocrafting.calculation.CraftingCalculatorImpl(repository, storage), gpmOutput, 1, CancellationToken.NONE).orElseThrow();
        d.check(plan.rootPattern().id().equals(item.get(DataComponents.INSTANCE.getPatternState()).id()), "real external request selects newly saved Processing Pattern UUID");
        d.check(plan.rootPattern().layout().type() == com.refinedmods.refinedstorage.api.autocrafting.PatternType.EXTERNAL, "real external request selected root layout is EXTERNAL");
        d.log.add("REAL_EXTERNAL_SELECTED_PATTERN uuid=" + plan.rootPattern().id() + " layout=" + plan.rootPattern().layout().type());
        try { crafting.startTask(gpmOutput, 1, Actor.EMPTY, false, CancellationToken.NONE); throw new AssertionError("real processing GPM unexpectedly started"); }
        catch (StackOverflowError failure) {
            d.check(Arrays.stream(failure.getStackTrace()).anyMatch(frame -> frame.getClassName().endsWith("AutocraftingNetworkComponentImpl") && frame.getMethodName().equals("addTask")), "real GPM processing fails before external chest dispatch at addTask");
        }
        d.check(chest.isEmpty(), "real external chest receives zero ingredients after processing request");
        d.check(crafting.getStatuses().isEmpty(), "real processing failure registers no task");
        for (var entry : before.entrySet()) d.check(storage.get(entry.getKey()) == entry.getValue(), "real processing failure leaves stored ingredient amount unchanged");
        d.log.add("REAL_EXTERNAL_PROCESSING tick=" + ticks + " target=7,100,7 chestItems=0 materialsUnchanged=true tasks=0");
    }
    private void verifyAndExternalCraft() {
        d.check(((net.minecraft.world.Container)level.getBlockEntity(externalPos)).isEmpty(), "real external chest remains empty 40 ticks after failed processing request");
        d.check(storage.get(new ItemResource(Items.STICK)) == 4, "real Autocrafter naturally ticks control to four sticks");
        d.check(crafting.getStatuses().isEmpty(), "real control job completes and leaves no active tasks");
        d.check(gpmRecipe.matches(gpmInput, level), "external GPM crafting grid matches actual recipe");
        for (var item : gpmInput.items()) if (!item.isEmpty()) d.check(storage.extract(ItemResource.ofItemStack(item), 1, Action.EXECUTE, Actor.EMPTY) == 1, "extract external crafting material from real network");
        var result = gpmRecipe.assemble(gpmInput);
        d.check(storage.insert(ItemResource.ofItemStack(result), result.getCount(), Action.EXECUTE, Actor.EMPTY) == 1, "return external GPM result to real network storage");
        d.check(storage.get(gpmOutput) == 1, "real network exact GPM lookup succeeds");
        var physical = blockStorage.resolve(0).orElseThrow();
        d.check(physical.getAll().stream().anyMatch(amount -> amount.resource().equals(gpmOutput) && amount.amount() == 1), "physical 1k Storage Block contains returned GPM item");
        d.log.add("REAL_BLOCK_PROBE_COMPLETE tick=" + ticks + " sticks=4 gpm=1");
    }
    void cleanup() {
        level.setChunkForced(0, 0, false);
        d.log.add("REAL_BLOCK_CLEANUP chunk0,0 forced=false; diagnostic blocks retained for inspection");
    }
}
