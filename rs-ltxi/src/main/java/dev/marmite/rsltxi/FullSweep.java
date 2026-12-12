package dev.marmite.rsltxi;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import com.refinedmods.refinedstorage.common.autocrafting.*;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.*;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.resources.*;
import net.minecraft.core.registries.Registries;
import java.util.*;

/** Runtime sweep of the scanner's full static-recursion inventory. No dependency mutation. */
final class FullSweep {
    private final Diagnostics d;
    FullSweep(Diagnostics diagnostics) { d = diagnostics; }
    void run(ServerLevel level) throws Exception {
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        JsonArray ids;
        try (var stream = FullSweep.class.getResourceAsStream("/diagnostic-recursive-recipes.json")) {
            ids = JsonParser.parseString(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
        }
        d.check(ids.size() == 26, "full recursive inventory has 26 recipes");
        for (var idElement : ids) {
            var id = Identifier.parse(idElement.getAsString());
            JsonObject json;
            try (var stream = level.getServer().getResourceManager().open(Identifier.fromNamespaceAndPath(id.getNamespace(), "recipe/" + id.getPath() + ".json"))) {
                json = JsonParser.parseString(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            }
            var holder = level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, id)).orElseThrow();
            var inputs = new ArrayList<ItemStack>();
            ItemStack output;
            ItemStack item;
            com.refinedmods.refinedstorage.api.autocrafting.Pattern pattern;
            if (holder.value() instanceof CraftingRecipe crafting) {
                var rows = json.getAsJsonArray("pattern");
                for (var row : rows) for (char key : row.getAsString().toCharArray()) inputs.add(key == ' ' ? ItemStack.EMPTY : ingredientStack(level, json.getAsJsonObject("key").get(String.valueOf(key))));
                var positioned = CraftingInput.ofPositioned(rows.get(0).getAsString().length(), rows.size(), inputs);
                d.check(crafting.matches(positioned.input(), level), "sweep actual recipe matches " + id);
                output = crafting.assemble(positioned.input());
                item = saveCraftingGrid(level, id, positioned);
                var decoded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, item).getOrThrow()).getOrThrow();
                var resolved = d.resolveCrafting(level, decoded);
                d.check(resolved.output().resource().equals(ItemResource.ofItemStack(output)) && resolved.output().amount() == output.getCount(), "sweep resolved actual assembled output " + id);
                pattern = resolved.pattern();
            } else {
                d.check(holder.value() instanceof liedge.ltxindustries.recipe.FabricatingRecipe, "sweep fabricating recipe loaded " + id);
                var actual = ((liedge.ltxindustries.recipe.FabricatingRecipe)holder.value()).generateItemResult(level);
                output = actual.resource().toStack((int)actual.amount());
                for (var element : json.getAsJsonArray("item_inputs")) {
                    var entry = element.getAsJsonObject();
                    var stack = ingredientStack(level, entry.get("ingredient"));
                    int amount = entry.has("count") ? entry.get("count").getAsInt() : 1;
                    stack.setCount(amount); inputs.add(stack);
                    if (entry.has("consume_chance")) d.log.add("SWEEP_PROCESSING_LIMITATION " + id + " consume_chance=" + entry.get("consume_chance") + " encoded as an ordinary processing input; machine execution not tested");
                }
                item = saveProcessingGrid(level, id, inputs, output);
                var decoded = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, item).getOrThrow()).getOrThrow();
                var constructor = PatternResolver.class.getDeclaredConstructor(); constructor.setAccessible(true);
                var method = PatternResolver.class.getDeclaredMethod("getProcessingPattern", PatternState.class, ItemStack.class); method.setAccessible(true);
                var resolved = (PatternResolver.ResolvedProcessingPattern)((Optional<?>)method.invoke(constructor.newInstance(), decoded.get(DataComponents.INSTANCE.getPatternState()), decoded)).orElseThrow();
                pattern = resolved.pattern();
            }
            var expected = ItemStack.CODEC.parse(ops, json.get("result")).getOrThrow();
            d.check(ItemStack.isSameItemSameComponents(output, expected) && output.getCount() == expected.getCount(), "sweep actual output equals recipe JSON " + id);
            d.log.add("SWEEP_PATTERN " + id + " " + ItemStack.CODEC.encodeStart(ops, item).getOrThrow());
            for (int i = 0; i < inputs.size(); i++) if (!inputs.get(i).isEmpty()) d.log.add("SWEEP_INPUT_RESOURCE " + id + " slot=" + i + " amount=" + inputs.get(i).getCount() + " key=" + ItemStack.CODEC.encodeStart(ops, ItemResource.ofItemStack(inputs.get(i)).toItemStack()).getOrThrow());
            d.log.add("SWEEP_OUTPUT_RESOURCE " + id + " amount=" + output.getCount() + " key=" + ItemStack.CODEC.encodeStart(ops, ItemResource.ofItemStack(output).toItemStack()).getOrThrow());
            d.networkStart("sweep " + id, pattern, ItemResource.ofItemStack(output), d.stored(inputs), !id.toString().equals("ltxi:shaped_recipes/wayfinder"));
            d.log.add("SWEEP_VERIFIED " + id);
        }
    }
    private PatternGridBlockEntity grid(ServerLevel level, PatternType type) throws Exception {
        var grid = new PatternGridBlockEntity(new net.minecraft.core.BlockPos(0, 100, 0), net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(Identifier.parse("refinedstorage:pattern_grid")).defaultBlockState());
        grid.setLevel(level);
        var setter = PatternGridBlockEntity.class.getDeclaredMethod("setPatternType", PatternType.class); setter.setAccessible(true); setter.invoke(grid, type);
        return grid;
    }
    private Object invoke(PatternGridBlockEntity grid, String name) throws Exception {
        var method = PatternGridBlockEntity.class.getDeclaredMethod(name); method.setAccessible(true); return method.invoke(grid);
    }
    private ItemStack saveGrid(ServerLevel level, Identifier id, PatternGridBlockEntity grid, PatternType type) throws Exception {
        grid.getPatternInput().setItem(0, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Identifier.parse("refinedstorage:pattern"))));
        invoke(grid, "createPattern");
        var output = ((net.minecraft.world.Container)invoke(grid, "getPatternOutput")).getItem(0);
        d.check(!output.isEmpty(), "sweep actual PatternGrid produced saved pattern " + id);
        d.check(grid.getPatternInput().isEmpty(), "sweep actual PatternGrid consumed blank pattern " + id);
        d.check(output.get(DataComponents.INSTANCE.getPatternState()).type() == type, "sweep saved PatternState has expected type " + id);
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var saved = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, output).getOrThrow()).getOrThrow();
        d.check(ItemStack.isSameItemSameComponents(output, saved), "sweep actual PatternGrid saved item codec roundtrip " + id);
        return saved;
    }
    private ItemStack saveCraftingGrid(ServerLevel level, Identifier id, CraftingInput.Positioned input) throws Exception {
        var grid = grid(level, PatternType.CRAFTING);
        var matrix = (net.minecraft.world.Container)invoke(grid, "getCraftingMatrix");
        for (int y=0; y<input.input().height(); y++) for (int x=0; x<input.input().width(); x++) matrix.setItem(x + input.left() + (y + input.top()) * 3, input.input().getItem(x + y * input.input().width()).copy());
        var saved = saveGrid(level, id, grid, PatternType.CRAFTING);
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var expected = CraftingPatternState.CODEC.encodeStart(ops, new CraftingPatternState(false, input)).getOrThrow();
        var actual = CraftingPatternState.CODEC.encodeStart(ops, saved.get(DataComponents.INSTANCE.getCraftingPatternState())).getOrThrow();
        d.check(expected.equals(actual), "sweep saved crafting inputs equal selected recipe grid " + id);
        return saved;
    }
    private ItemStack saveProcessingGrid(ServerLevel level, Identifier id, List<ItemStack> inputs, ItemStack output) throws Exception {
        var grid = grid(level, PatternType.PROCESSING);
        var inputContainer = (com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer)invoke(grid, "getProcessingInput");
        var outputContainer = (com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer)invoke(grid, "getProcessingOutput");
        for (int i=0; i<inputs.size(); i++) inputContainer.set(i, new ResourceAmount(ItemResource.ofItemStack(inputs.get(i)), inputs.get(i).getCount()));
        var expectedOutput = new ResourceAmount(ItemResource.ofItemStack(output), output.getCount());
        outputContainer.set(0, expectedOutput);
        var saved = saveGrid(level, id, grid, PatternType.PROCESSING);
        var state = saved.get(DataComponents.INSTANCE.getProcessingPatternState());
        var expectedInputs = inputs.stream().map(stack -> new ResourceAmount(ItemResource.ofItemStack(stack), stack.getCount())).toList();
        d.check(state.ingredients().stream().flatMap(Optional::stream).map(ProcessingPatternState.ProcessingIngredient::input).toList().equals(expectedInputs), "sweep saved processing inputs retain components and amounts " + id);
        d.check(state.outputs().stream().flatMap(Optional::stream).toList().equals(List.of(expectedOutput)), "sweep saved processing output equals actual Fabricator result " + id);
        return saved;
    }
    private ItemStack ingredientStack(ServerLevel level, JsonElement json) {
        var ops = level.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var ingredient = Ingredient.CODEC.parse(ops, json).getOrThrow();
        ItemStack stack;
        if (json.isJsonObject() && json.getAsJsonObject().has("components")) {
            var stackJson = new JsonObject();
            stackJson.add("id", json.getAsJsonObject().get("items"));
            stackJson.add("components", json.getAsJsonObject().get("components"));
            stack = ItemStack.CODEC.parse(ops, stackJson).getOrThrow();
        } else stack = ingredient.items().map(holder -> new ItemStack(holder.value())).filter(ingredient::test).findFirst().orElseThrow();
        d.check(ingredient.test(stack), "sweep chosen stack satisfies ingredient " + json);
        return stack;
    }
}
