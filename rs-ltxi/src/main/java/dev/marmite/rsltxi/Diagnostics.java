package dev.marmite.rsltxi;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import com.refinedmods.refinedstorage.common.autocrafting.*;
import com.refinedmods.refinedstorage.api.autocrafting.*;
import com.refinedmods.refinedstorage.api.autocrafting.calculation.*;
import com.refinedmods.refinedstorage.api.autocrafting.task.*;
import com.refinedmods.refinedstorage.api.storage.*;
import com.refinedmods.refinedstorage.api.storage.root.*;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternType;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import liedge.ltxindustries.lib.upgrades.UpgradeEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("rs_ltxi_diagnostics")
public final class Diagnostics {
    final List<String> log = new ArrayList<>();
    private int assertions;
    private RealBlockProbe realBlocks;
    public Diagnostics(net.neoforged.bus.api.IEventBus modBus) { EquivalentRecipe.SERIALIZERS.register(modBus); NeoForge.EVENT_BUS.addListener(this::started); NeoForge.EVENT_BUS.addListener(this::tick); }
    void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        assertions++;
        log.add("CHECK " + message);
    }
    private void started(ServerStartedEvent event) {
        try {
            run(event.getServer().overworld());
            realBlocks = new RealBlockProbe(this, event.getServer().overworld());
            realBlocks.setup();
        } catch (Throwable error) { finish(event.getServer(), error); }
    }
    private void tick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (realBlocks == null) return;
        try { if (realBlocks.tick()) finish(event.getServer(), null); }
        catch (Throwable error) { finish(event.getServer(), error); }
    }
    private void finish(net.minecraft.server.MinecraftServer server, Throwable error) {
        if (realBlocks != null) {
            try { realBlocks.cleanup(); } catch (Throwable cleanupError) { if (error == null) error = cleanupError; else error.addSuppressed(cleanupError); }
        }
        realBlocks = null;
        if (error != null) error.printStackTrace();
        try {
            Files.write(Path.of("diagnostic-report.txt"), log);
            if (error == null) {
                Files.writeString(Path.of("diagnostic-result.txt"), "PASS assertions=" + assertions);
                System.out.println("RS_LTXI_DIAGNOSTICS_PASS assertions=" + assertions);
            }
        } catch (Exception failure) { failure.printStackTrace(); }
        finally { server.halt(false); }
    }
    private void run(ServerLevel level) throws Exception {
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var omitted = JsonParser.parseString("{\"upgrade\":\"ltxi:gpm_parallel\"}");
        var explicit = JsonParser.parseString("{\"upgrade\":\"ltxi:gpm_parallel\",\"rank\":1}");
        var first = UpgradeEntry.CODEC.parse(ops, omitted).getOrThrow();
        var second = UpgradeEntry.CODEC.parse(ops, explicit).getOrThrow();
        check(first.equals(second) && first.rank() == 1, "rank omitted equals explicit rank 1");
        log.add("CANONICAL " + UpgradeEntry.CODEC.encodeStart(ops, first).getOrThrow());
        new FullSweep(this).run(level);
        new InventoryClassification(this).run(level);
        processingComparisons(level);
        equivalentCustomRecipe(level);
        for (String path : List.of("vanilla_sticks", "assembler", "geo_synthesizer_parallel_1", "gpm_parallel_1", "gpm_parallel_2", "standard_machine_systems_1", "standard_machine_systems_2")) {
            try (var stream = path.equals("vanilla_sticks") ? new java.io.ByteArrayInputStream("{\"key\":{\"p\":\"minecraft:oak_planks\"},\"pattern\":[\"p\",\"p\"],\"result\":{\"id\":\"minecraft:stick\",\"count\":4}}".getBytes(java.nio.charset.StandardCharsets.UTF_8)) : level.getServer().getResourceManager().open(Identifier.parse("ltxi:recipe/shaped_recipes/" + path + ".json"))) {
                var json = JsonParser.parseString(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                var keys = json.getAsJsonObject("key");
                var rows = json.getAsJsonArray("pattern");
                var stacks = new ArrayList<ItemStack>();
                for (var row : rows) for (char c : row.getAsString().toCharArray()) {
                    if (c == ' ') { stacks.add(ItemStack.EMPTY); continue; }
                    var key = keys.get(String.valueOf(c));
                    JsonObject stack = new JsonObject();
                    if (key.isJsonPrimitive()) stack.add("id", key);
                    else {
                        var obj = key.getAsJsonObject();
                        stack.add("id", obj.get("items"));
                        if (obj.has("components")) stack.add("components", obj.get("components"));
                    }
                    stacks.add(ItemStack.CODEC.parse(ops, stack).getOrThrow());
                }
                var positioned = CraftingInput.ofPositioned(rows.get(0).getAsString().length(), rows.size(), stacks);
                var input = positioned.input();
                var holder = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
                var recipe = holder.value();
                check(recipe.matches(input, level), path + " recipe matches");
                var expected = ItemStack.CODEC.parse(ops, json.get("result")).getOrThrow();
                var actual = recipe.assemble(input);
                if (path.equals("geo_synthesizer_parallel_1")) {
                    var remaining = recipe.getRemainingItems(input);
                    long buckets = remaining.stream().filter(stack -> stack.is(net.minecraft.world.item.Items.BUCKET)).mapToLong(ItemStack::getCount).sum();
                    check(buckets == 2, "Geo Synthesizer water/lava recipe returns two buckets");
                    log.add("REMAINDERS " + path + " buckets=" + buckets);
                }
                if (path.equals("gpm_parallel_1")) {
                    patternGridComparisons(level, stacks, actual);
                    externalGpmComparison(level, input, recipe, actual);
                }
                check(ItemStack.isSameItemSameComponents(expected, actual) && expected.getCount() == actual.getCount(), path + " assemble preserves expected components");
                log.add("RECIPE " + holder.id() + " input=" + CraftingPatternState.CODEC.encodeStart(ops, new CraftingPatternState(false, positioned)).getOrThrow());
                log.add("OUTPUT " + ItemStack.CODEC.encodeStart(ops, actual).getOrThrow());
                if (json.getAsJsonObject("result").has("components")) check(!ItemResource.ofItemStack(actual).equals(new ItemResource(actual.getItem())), path + " resource distinguishes bare item");
                for (boolean fuzzy : List.of(false, true)) {
                    var state = new PatternState(UUID.randomUUID(), PatternType.CRAFTING);
                    var pattern = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("refinedstorage:pattern")));
                    pattern.set(DataComponents.INSTANCE.getPatternState(), state);
                    pattern.set(DataComponents.INSTANCE.getCraftingPatternState(), new CraftingPatternState(fuzzy, positioned));
                    var encoded = ItemStack.CODEC.encodeStart(ops, pattern).getOrThrow();
                    var decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
                    check(ItemStack.isSameItemSameComponents(pattern, decoded), path + " pattern codec roundtrip fuzzy=" + fuzzy);
                    var constructor = PatternResolver.class.getDeclaredConstructor(); constructor.setAccessible(true);
                    var resolver = constructor.newInstance();
                    var method = PatternResolver.class.getDeclaredMethod("getCraftingPattern", ItemStack.class, net.minecraft.world.level.Level.class, PatternState.class); method.setAccessible(true);
                    var resolved = (PatternResolver.ResolvedCraftingPattern)((Optional<?>)method.invoke(resolver, decoded, level, state)).orElseThrow();
                    check(resolved.output().resource().equals(ItemResource.ofItemStack(actual)), path + " resolved output identity fuzzy=" + fuzzy);
                    log.add("PATTERN fuzzy=" + fuzzy + " " + encoded);
                    log.add("RESOLVED output=" + ItemStack.CODEC.encodeStart(ops, ((ItemResource)resolved.output().resource()).toItemStack()).getOrThrow() + " amount=" + resolved.output().amount());
                    for (int i = 0; i < input.size(); i++) if (!input.getItem(i).isEmpty()) {
                        boolean contains = resolved.inputs().get(i).contains(ItemResource.ofItemStack(input.getItem(i)));
                        log.add("CANDIDATE fuzzy=" + fuzzy + " slot=" + i + " originalIncluded=" + contains + " candidateCount=" + resolved.inputs().get(i).size());
                        if (!fuzzy) check(contains, path + " exact input identity slot=" + i);
                        if (fuzzy && !input.getItem(i).getComponentsPatch().isEmpty()) check(!contains, path + " fuzzy loses component-bearing candidate slot=" + i);
                    }
                    var repository = new PatternRepositoryImpl();
                    repository.add(resolved.pattern(), 0);
                    var storage = new StorageImpl();
                    for (var stack : stacks) if (!stack.isEmpty()) storage.insert(ItemResource.ofItemStack(stack), 1, Action.EXECUTE, Actor.EMPTY);
                    var root = new RootStorageImpl(); root.addSource(storage);
                    log.add("PLAN_START " + path + " fuzzy=" + fuzzy);
                    try {
                        var plan = TaskPlanCraftingCalculatorListener.calculatePlan(new CraftingCalculatorImpl(repository, root), resolved.output().resource(), 1, CancellationToken.NONE);
                        log.add("PLAN_RESULT present=" + plan.isPresent());
                        boolean expectedPlan = !(fuzzy && (path.equals("gpm_parallel_2") || path.equals("standard_machine_systems_2")));
                        check(plan.isPresent() == expectedPlan, path + " expected planner availability fuzzy=" + fuzzy);
                        if (plan.isPresent()) {
                            networkStart(path + " fuzzy=" + fuzzy, resolved.pattern(), resolved.output().resource(), root, json.getAsJsonObject("result").has("components"));
                            if (path.equals("gpm_parallel_1") && !fuzzy) {
                                var explicitResult = json.getAsJsonObject("result").deepCopy();
                                explicitResult.getAsJsonObject("components").getAsJsonObject("ltxi:upgrade").addProperty("rank", 1);
                                var explicitStack = ItemStack.CODEC.parse(ops, explicitResult).getOrThrow();
                                check(ItemResource.ofItemStack(explicitStack).equals(resolved.output().resource()), "explicit rank 1 ResourceKey equality");
                                var explicitPattern = new Pattern(UUID.randomUUID(), PatternLayout.internal(resolved.pattern().layout().ingredients(), List.of(new com.refinedmods.refinedstorage.api.resource.ResourceAmount(ItemResource.ofItemStack(explicitStack), 1)), List.of()));
                                networkStart("gpm rank1 explicit", explicitPattern, ItemResource.ofItemStack(explicitStack), root, true);
                            }
                            var task = new TaskImpl(plan.get(), Actor.EMPTY, false);
                            for (int step = 0; step < 15; step++) {
                                log.add("TASK step=" + step + " state=" + task.getState());
                                task.step(root, layout -> List.of(), StepBehavior.DEFAULT, TaskListener.EMPTY);
                                if (task.getState() == TaskState.COMPLETED) break;
                            }
                            log.add("TASK_FINAL state=" + task.getState() + " outputStored=" + root.get(resolved.output().resource()));
                            check(task.getState() == TaskState.COMPLETED && root.get(resolved.output().resource()) == resolved.output().amount(), path + " direct task completes");
                            if (path.equals("geo_synthesizer_parallel_1")) check(root.get(new ItemResource(net.minecraft.world.item.Items.BUCKET)) == 2, "RS direct task inserts two crafting remainder buckets");
                        }
                    } catch (Throwable failure) { throw new AssertionError(path + " planner/execution unexpected failure", failure); }
                }
            }
        }
    }
    PatternResolver.ResolvedCraftingPattern resolveCrafting(ServerLevel level, ItemStack item) throws Exception {
        var constructor = PatternResolver.class.getDeclaredConstructor(); constructor.setAccessible(true);
        var method = PatternResolver.class.getDeclaredMethod("getCraftingPattern", ItemStack.class, net.minecraft.world.level.Level.class, PatternState.class); method.setAccessible(true);
        return (PatternResolver.ResolvedCraftingPattern)((Optional<?>)method.invoke(constructor.newInstance(), item, level, item.get(DataComponents.INSTANCE.getPatternState()))).orElseThrow();
    }
    RootStorageImpl stored(List<ItemStack> inputs) {
        var storage = new StorageImpl();
        for (var input : inputs) if (!input.isEmpty()) storage.insert(ItemResource.ofItemStack(input), input.getCount(), Action.EXECUTE, Actor.EMPTY);
        var root = new RootStorageImpl(); root.addSource(storage); return root;
    }
    private void patternGridComparisons(ServerLevel level, List<ItemStack> inputs, ItemStack expected) throws Exception {
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var type = com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridBlockEntity.class;
        var player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(UUID.randomUUID(), "RecipeDiagnostic"));
        JsonElement manualState = null;
        for (boolean transfer : List.of(false, true)) {
            var grid = new com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridBlockEntity(new net.minecraft.core.BlockPos(0, 100, 0), BuiltInRegistries.BLOCK.getValue(Identifier.parse("refinedstorage:pattern_grid")).defaultBlockState());
            grid.setLevel(level);
            if (transfer) {
                var method = type.getDeclaredMethod("transferCraftingRecipe", net.minecraft.world.entity.player.Player.class, List.class); method.setAccessible(true);
                var candidates = new ArrayList<List<ItemResource>>();
                for (var input : inputs) candidates.add(input.isEmpty() ? new ArrayList<>() : new ArrayList<>(List.of(ItemResource.ofItemStack(input))));
                method.invoke(grid, player, candidates);
            } else {
                var getter = type.getDeclaredMethod("getCraftingMatrix"); getter.setAccessible(true);
                var matrix = (net.minecraft.world.Container)getter.invoke(grid);
                for (int i = 0; i < inputs.size(); i++) matrix.setItem(i, inputs.get(i).copy());
            }
            grid.getPatternInput().setItem(0, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("refinedstorage:pattern"))));
            var create = type.getDeclaredMethod("createPattern"); create.setAccessible(true); create.invoke(grid);
            var getter = type.getDeclaredMethod("getPatternOutput"); getter.setAccessible(true);
            var item = ((net.minecraft.world.Container)getter.invoke(grid)).getItem(0);
            check(!item.isEmpty(), "PatternGrid creates output transfer=" + transfer);
            check(grid.getPatternInput().getItem(0).isEmpty(), "PatternGrid consumes blank pattern transfer=" + transfer);
            var encoded = ItemStack.CODEC.encodeStart(ops, item).getOrThrow();
            log.add("GRID_PATTERN transfer=" + transfer + " " + encoded);
            var decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
            var state = CraftingPatternState.CODEC.encodeStart(ops, decoded.get(DataComponents.INSTANCE.getCraftingPatternState())).getOrThrow();
            if (!transfer) manualState = state; else check(manualState.equals(state), "manual and JEI server transfer CraftingPatternState identical");
            var resolved = resolveCrafting(level, decoded);
            check(resolved.output().resource().equals(ItemResource.ofItemStack(expected)), "PatternGrid expected resolved GPM1 transfer=" + transfer);
            networkStart("actual_grid transfer=" + transfer, resolved.pattern(), resolved.output().resource(), stored(inputs), true);
        }
    }
    private void equivalentCustomRecipe(ServerLevel level) throws Exception {
        var input = CraftingInput.ofPositioned(1, 1, List.of(new ItemStack(net.minecraft.world.item.Items.STICK)));
        var holder = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input.input(), level).orElseThrow();
        check(holder.value() instanceof EquivalentRecipe, "real custom recipe loaded and matched by RecipeManager");
        log.add("CUSTOM_RECIPE " + holder.id() + " implementation=" + holder.value().getClass().getName());
        var actual = holder.value().assemble(input.input());
        var expectedJson = JsonParser.parseString("{\"id\":\"ltxi:upgrade_module\",\"components\":{\"ltxi:upgrade\":{\"upgrade\":\"ltxi:gpm_parallel\"}}}");
        var expected = ItemStack.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), expectedJson).getOrThrow();
        check(ItemStack.isSameItemSameComponents(actual, expected) && actual.getCount() == expected.getCount(), "real custom assemble produces identical GPM1");
        var item = com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridBlockEntity.createPatternStack(PatternType.CRAFTING);
        item.set(DataComponents.INSTANCE.getCraftingPatternState(), new CraftingPatternState(false, input));
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        log.add("CUSTOM_PATTERN " + ItemStack.CODEC.encodeStart(ops, item).getOrThrow());
        var resolved = resolveCrafting(level, item);
        check(resolved.output().resource().equals(ItemResource.ofItemStack(actual)), "custom recipe assemble matches resolved output");
        networkStart("real_custom_recipe", resolved.pattern(), resolved.output().resource(), stored(input.input().items()), true);
    }
    private void externalGpmComparison(ServerLevel level, CraftingInput input, CraftingRecipe recipe, ItemStack expected) throws Exception {
        var ingredients = new ArrayList<Optional<ProcessingPatternState.ProcessingIngredient>>();
        for (var stack : input.items()) if (!stack.isEmpty()) ingredients.add(Optional.of(new ProcessingPatternState.ProcessingIngredient(new com.refinedmods.refinedstorage.api.resource.ResourceAmount(ItemResource.ofItemStack(stack), 1), List.of())));
        var output = new com.refinedmods.refinedstorage.api.resource.ResourceAmount(ItemResource.ofItemStack(expected), expected.getCount());
        var state = new PatternState(UUID.randomUUID(), PatternType.PROCESSING);
        var item = com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridBlockEntity.createPatternStack(PatternType.PROCESSING);
        item.set(DataComponents.INSTANCE.getPatternState(), state);
        item.set(DataComponents.INSTANCE.getProcessingPatternState(), new ProcessingPatternState(ingredients, List.of(Optional.of(output))));
        var constructor = PatternResolver.class.getDeclaredConstructor(); constructor.setAccessible(true);
        var method = PatternResolver.class.getDeclaredMethod("getProcessingPattern", PatternState.class, ItemStack.class); method.setAccessible(true);
        var resolved = (PatternResolver.ResolvedProcessingPattern)((Optional<?>)method.invoke(constructor.newInstance(), state, item)).orElseThrow();
        log.add("GPM_PROCESSING_PATTERN " + ItemStack.CODEC.encodeStart(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), item).getOrThrow());
        networkStart("processing_gpm1_external_dispatch", resolved.pattern(), output.resource(), stored(input.items()), true);
        var root = stored(input.items());
        check(recipe.matches(input, level), "manual external GPM1 input matches real recipe");
        for (var stack : input.items()) if (!stack.isEmpty()) check(root.extract(ItemResource.ofItemStack(stack), 1, Action.EXECUTE, Actor.EMPTY) == 1, "manual external input extracted");
        var crafted = recipe.assemble(input);
        check(ItemStack.isSameItemSameComponents(crafted, expected) && crafted.getCount() == expected.getCount(), "manual external assemble exact GPM1 output");
        check(root.insert(ItemResource.ofItemStack(crafted), crafted.getCount(), Action.EXECUTE, Actor.EMPTY) == crafted.getCount(), "external crafted GPM1 inserted into RS storage");
        check(root.get(output.resource()) == expected.getCount(), "external crafted GPM1 discoverable by exact resource lookup");
    }
    private void processingComparisons(ServerLevel level) throws Exception {
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        for (String name : List.of("ultimate_machine_systems", "enchantment/ammo_scavenger", "enchantment/fortune", "enchantment/looting", "eca_capacity", "fabricator_upgrade", "targeting/all")) {
            String location = "ltxi:recipe/fabricating/upgrades/" + name + "_1.json";
            try (var stream = level.getServer().getResourceManager().open(Identifier.parse(location))) {
                var json = JsonParser.parseString(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                var ingredients = new ArrayList<Optional<ProcessingPatternState.ProcessingIngredient>>();
                var storage = new StorageImpl();
                for (var element : json.getAsJsonArray("item_inputs")) {
                    var entry = element.getAsJsonObject();
                    var ingredient = entry.get("ingredient");
                    var inputJson = new JsonObject();
                    if (ingredient.isJsonPrimitive()) inputJson.add("id", ingredient);
                    else {
                        inputJson.add("id", ingredient.getAsJsonObject().get("items"));
                        inputJson.add("components", ingredient.getAsJsonObject().get("components"));
                    }
                    var stack = ItemStack.CODEC.parse(ops, inputJson).getOrThrow();
                    var amount = new com.refinedmods.refinedstorage.api.resource.ResourceAmount(ItemResource.ofItemStack(stack), entry.has("count") ? entry.get("count").getAsLong() : 1);
                    storage.insert(amount.resource(), amount.amount(), Action.EXECUTE, Actor.EMPTY);
                    ingredients.add(Optional.of(new ProcessingPatternState.ProcessingIngredient(amount, List.of())));
                }
                var outputStack = ItemStack.CODEC.parse(ops, json.get("result")).getOrThrow();
                var output = new com.refinedmods.refinedstorage.api.resource.ResourceAmount(ItemResource.ofItemStack(outputStack), outputStack.getCount());
                var processing = new ProcessingPatternState(ingredients, List.of(Optional.of(output)));
                var state = new PatternState(UUID.randomUUID(), PatternType.PROCESSING);
                var item = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("refinedstorage:pattern")));
                item.set(DataComponents.INSTANCE.getPatternState(), state);
                item.set(DataComponents.INSTANCE.getProcessingPatternState(), processing);
                var encoded = ItemStack.CODEC.encodeStart(ops, item).getOrThrow();
                var decoded = ItemStack.CODEC.parse(ops, encoded).getOrThrow();
                check(ItemStack.isSameItemSameComponents(item, decoded), name + " processing pattern codec");
                log.add("PROCESSING_PATTERN " + name + " " + encoded);
                var constructor = PatternResolver.class.getDeclaredConstructor(); constructor.setAccessible(true);
                var method = PatternResolver.class.getDeclaredMethod("getProcessingPattern", PatternState.class, ItemStack.class); method.setAccessible(true);
                var resolved = (PatternResolver.ResolvedProcessingPattern)((Optional<?>)method.invoke(constructor.newInstance(), state, decoded)).orElseThrow();
                var root = new RootStorageImpl(); root.addSource(storage);
                boolean expectedOverflow = Set.of("ultimate_machine_systems", "enchantment/fortune", "targeting/all").contains(name);
                networkStart("processing " + name, resolved.pattern(), output.resource(), root, expectedOverflow);
                // Isolate recipe implementation: same output, one ordinary input, internal layout.
                var simpleInput = ItemResource.ofItemStack(new ItemStack(net.minecraft.world.item.Items.STICK));
                root.insert(simpleInput, 1, Action.EXECUTE, Actor.EMPTY);
                var simple = new Pattern(UUID.randomUUID(), PatternLayout.internal(List.of(new com.refinedmods.refinedstorage.api.autocrafting.Ingredient(1, List.of(simpleInput))), List.of(output), List.of()));
                networkStart("synthetic_internal " + name, simple, output.resource(), root, expectedOverflow);
            }
        }
    }
    void networkStart(String label, Pattern pattern, com.refinedmods.refinedstorage.api.resource.ResourceKey output, RootStorageImpl root, Boolean expectOverflow) {
                            try (var executor = java.util.concurrent.Executors.newSingleThreadExecutor()) {
                                var network = new com.refinedmods.refinedstorage.api.network.impl.autocrafting.AutocraftingNetworkComponentImpl(() -> root, executor);
                                var added = new java.util.concurrent.atomic.AtomicInteger();
                                var externalCalls = new java.util.concurrent.atomic.AtomicInteger();
                                var provider = (com.refinedmods.refinedstorage.api.network.autocrafting.PatternProvider)java.lang.reflect.Proxy.newProxyInstance(Diagnostics.class.getClassLoader(), new Class<?>[]{com.refinedmods.refinedstorage.api.network.autocrafting.PatternProvider.class}, (proxy, calledMethod, arguments) -> {
                                    if (calledMethod.getName().equals("insertAll")) { externalCalls.incrementAndGet(); return ExternalPatternSink.Result.ACCEPTED; }
                                    if (calledMethod.getName().equals("addTask")) { added.incrementAndGet(); return null; }
                                    if (calledMethod.getName().equals("hashCode")) return System.identityHashCode(proxy);
                                    if (calledMethod.getName().equals("equals")) return proxy == arguments[0];
                                    if (calledMethod.getName().equals("toString")) return "DiagnosticPatternProvider";
                                    throw new UnsupportedOperationException(calledMethod.getName());
                                });
                                network.add(provider, pattern, 0);
                                check(network.getProviderByPattern(pattern) == provider, label + " network provider registered");
                                try {
                                    var started = network.startTask(output, 1, Actor.EMPTY, false, CancellationToken.NONE);
                                    log.add("NETWORK_START " + label + " present=" + started.isPresent() + " providerAddCalls=" + added.get());
                                    check((expectOverflow == null || !expectOverflow) && started.isPresent() && added.get() == 1, label + " expected normal dispatch");
                                } catch (StackOverflowError failure) {
                                    log.add("NETWORK_START_ERROR " + label + " StackOverflowError providerAddCalls=" + added.get() + " externalInsertCalls=" + externalCalls.get());
                                    check((expectOverflow == null || expectOverflow) && added.get() == 0 && externalCalls.get() == 0, label + " expected overflow before dispatch");
                                    check(Arrays.stream(failure.getStackTrace()).anyMatch(frame -> frame.getClassName().endsWith("AutocraftingNetworkComponentImpl") && frame.getMethodName().equals("addTask")), label + " overflow originates in network addTask");
                                    check(Arrays.stream(failure.getStackTrace()).anyMatch(frame -> frame.getClassName().equals("liedge.ltxindustries.lib.upgrades.Upgrade") && frame.getMethodName().equals("toString")), label + " overflow includes Upgrade.toString recursion");
                                    for (var frame : failure.getStackTrace()) if (frame.getClassName().contains("AutocraftingNetworkComponentImpl") || frame.getClassName().contains("Pattern") || frame.getClassName().contains("ItemResource") || frame.getClassName().contains("UpgradeEntry")) log.add("NETWORK_FRAME " + frame);
                                }
                            }
    }
}
