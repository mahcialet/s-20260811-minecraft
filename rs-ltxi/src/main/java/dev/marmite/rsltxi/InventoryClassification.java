package dev.marmite.rsltxi;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import liedge.ltxindustries.item.UpgradableEquipmentItem;
import liedge.ltxindustries.recipe.FabricatingRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import java.nio.file.*;
import java.util.*;

/** Classifies the packaged ingredient representations, not arbitrary user-added stack components. */
final class InventoryClassification {
    private final Diagnostics d;
    private ServerLevel level;
    private int craftingTotal, craftingLoaded, fabricatingTotal, fabricatingLoaded, positives, refreshes;
    private final Set<String> positiveRecipes = new TreeSet<>();
    private final Set<String> refreshRecipes = new TreeSet<>();
    private final JsonArray results = new JsonArray();
    InventoryClassification(Diagnostics diagnostics) { d = diagnostics; }
    void run(ServerLevel world) throws Exception {
        level = world;
        JsonArray inventory;
        try (var stream = getClass().getResourceAsStream("/diagnostic-classification-recipes.json")) {
            inventory = JsonParser.parseString(new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonArray();
        }
        d.check(inventory.size() == 414, "classification source inventory contains all 414 recipes");
        for (var element : inventory) {
            var source = element.getAsJsonObject();
            String type = source.get("recipe_type").getAsString();
            boolean crafting = type.equals("minecraft:crafting_shaped") || type.equals("minecraft:crafting_shapeless");
            if (!crafting && !type.equals("ltxi:fabricating")) continue;
            if (crafting) craftingTotal++; else fabricatingTotal++;
            String id = source.get("recipe_id").getAsString();
            var json = source.getAsJsonObject("recipe_json");
            var row = new JsonObject(); row.addProperty("recipe_id", id); row.addProperty("recipe_type", type);
            results.add(row);
            var holder = level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, Identifier.parse(id)));
            row.addProperty("loaded", holder.isPresent());
            if (json.has("neoforge:conditions")) row.add("conditions", json.get("neoforge:conditions"));
            if (holder.isEmpty()) {
                d.check(json.has("neoforge:conditions"), "unloaded target has explicit recipe conditions " + id);
                var skip = new JsonObject(); skip.addProperty("status", "unloaded_conditional");
                row.add(crafting ? "remainder" : "dynamic_output", skip);
                d.log.add("CLASSIFICATION_UNLOADED " + id + " conditions=" + json.get("neoforge:conditions"));
                for (var condition : json.getAsJsonArray("neoforge:conditions")) {
                    var object = condition.getAsJsonObject();
                    if (object.get("type").getAsString().equals("neoforge:mod_loaded")) {
                        boolean loaded = net.neoforged.fml.ModList.get().isLoaded(object.get("modid").getAsString());
                        row.addProperty("condition_mod_loaded", loaded);
                        d.check(!loaded, "unloaded conditional target required mod is absent " + id);
                    }
                }
                continue;
            }
            if (crafting) {
                craftingLoaded++;
                d.check(holder.get().value() instanceof CraftingRecipe, "classification actual crafting recipe " + id);
                row.add("remainder", crafting(id, json, (CraftingRecipe)holder.get().value()));
            } else {
                fabricatingLoaded++;
                d.check(holder.get().value() instanceof FabricatingRecipe, "classification actual Fabricator recipe " + id);
                row.add("dynamic_output", fabricating(id, (FabricatingRecipe)holder.get().value()));
            }
        }
        d.check(craftingTotal == 82 && fabricatingTotal == 120, "whole inventory coverage 82 normal crafting and 120 Fabricator recipes");
        d.check(craftingLoaded == 81 && fabricatingLoaded == 120, "expected runtime coverage 81 loaded crafting, one conditional unloaded, all 120 Fabricator");
        d.check(positiveRecipes.contains("ltxi:shaped_recipes/geo_synthesizer_parallel_1"), "whole inventory finds known water/lava bucket remainder recipe");
        d.check(!positiveRecipes.contains("ltxi:shaped_recipes/gpm_parallel_1"), "whole inventory GPM1 default ingredients have no observed remainder");
        d.check(refreshRecipes.contains("ltxi:fabricating/epsilon_drill"), "whole inventory finds epsilon drill equipment refresh branch");
        d.check(!refreshRecipes.contains("ltxi:fabricating/upgrades/gpm_parallel_3"), "whole inventory upgrade module avoids equipment refresh branch");
        var report = new JsonObject();
        report.addProperty("scope", "Packaged recipe components plus registered Ingredient.items default stacks; every admitted alternative passes Ingredient.test. Each alternative is exercised in its slot against the actual recipe. Arbitrary added components and Cartesian cross-slot combinations are not enumerated; observed absence is limited to these representations.");
        var coverage = new JsonObject();
        coverage.addProperty("crafting_total", craftingTotal); coverage.addProperty("crafting_loaded", craftingLoaded); coverage.addProperty("crafting_unloaded", craftingTotal-craftingLoaded);
        coverage.addProperty("fabricating_total", fabricatingTotal); coverage.addProperty("fabricating_loaded", fabricatingLoaded);
        coverage.addProperty("remainder_positive_recipes", positives); coverage.addProperty("equipment_refresh_recipes", refreshes);
        report.add("coverage", coverage); report.add("recipes", results);
        Files.writeString(Path.of("recipe-classification.json"), new GsonBuilder().setPrettyPrinting().create().toJson(report) + "\n");
        var artifactBytes = Files.readAllBytes(Path.of("recipe-classification.json"));
        d.log.add("CLASSIFICATION_ARTIFACT_SHA256 " + java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(artifactBytes)));
        d.log.add("CLASSIFICATION_COVERAGE " + coverage);
        d.log.add("CLASSIFICATION_REMAINDER_POSITIVES " + positiveRecipes);
        d.log.add("CLASSIFICATION_EQUIPMENT_REFRESH " + refreshRecipes);
    }
    private JsonObject crafting(String id, JsonObject json, CraftingRecipe recipe) throws Exception {
        d.check(recipe.getClass() == ShapedRecipe.class || recipe.getClass() == ShapelessRecipe.class, "remainder enumeration uses exact vanilla recipe implementation " + id);
        d.check(recipe.getClass().getMethod("getRemainingItems", CraftingInput.class).getDeclaringClass() == CraftingRecipe.class, "remainder enumeration uses default slotwise CraftingRecipe method " + id);
        var slots = new ArrayList<JsonElement>();
        int width, height;
        if (json.has("pattern")) {
            var rows = json.getAsJsonArray("pattern"); width = rows.get(0).getAsString().length(); height = rows.size();
            for (var row : rows) for (char c : row.getAsString().toCharArray()) slots.add(c == ' ' ? null : json.getAsJsonObject("key").get(String.valueOf(c)));
        } else {
            json.getAsJsonArray("ingredients").forEach(slots::add); width = Math.min(3, slots.size()); height = (slots.size()+width-1)/width;
            while (slots.size() < width*height) slots.add(null);
        }
        var alternatives = new ArrayList<List<ItemStack>>();
        var variantsJson = new JsonArray();
        int candidateCount = 0, rejectedDefaults = 0;
        for (int slot=0; slot<slots.size(); slot++) {
            if (slots.get(slot) == null) { alternatives.add(List.of(ItemStack.EMPTY)); continue; }
            var ingredientJson = slots.get(slot);
            var ingredient = Ingredient.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), ingredientJson).getOrThrow();
            var candidates = new LinkedHashMap<String, ItemStack>();
            var slotReport = new JsonObject(); slotReport.addProperty("slot", slot); slotReport.add("ingredient", ingredientJson);
            var enumerated = new JsonArray();
            for (var holder : ingredient.items().toList()) {
                var plain = new ItemStack(holder.value());
                boolean plainMatches = ingredient.test(plain);
                var candidate = new JsonObject(); candidate.add("default_stack", encode(plain)); candidate.addProperty("default_matches", plainMatches);
                if (plainMatches) candidates.put(encode(plain).toString(), plain); else rejectedDefaults++;
                if (ingredientJson.isJsonObject() && ingredientJson.getAsJsonObject().has("components")) {
                    var stackJson = new JsonObject(); stackJson.addProperty("id", BuiltInRegistries.ITEM.getKey(holder.value()).toString()); stackJson.add("components", ingredientJson.getAsJsonObject().get("components"));
                    var patched = ItemStack.CODEC.parse(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), stackJson).getOrThrow();
                    boolean matches = ingredient.test(patched); candidate.add("packaged_components_stack", encode(patched)); candidate.addProperty("packaged_components_matches", matches);
                    if (matches) candidates.put(encode(patched).toString(), patched);
                }
                enumerated.add(candidate);
            }
            d.check(!candidates.isEmpty(), "classification ingredient has valid enumerated alternative " + id + " slot=" + slot);
            candidates.values().forEach(stack -> d.check(ingredient.test(stack), "classification admitted alternative matches " + id + " slotIngredient=" + ingredientJson));
            alternatives.add(new ArrayList<>(candidates.values())); candidateCount += candidates.size();
            slotReport.add("enumerated_items", enumerated); slotReport.addProperty("valid_stack_count", candidates.size()); variantsJson.add(slotReport);
        }
        var baseline = new ArrayList<ItemStack>(); alternatives.forEach(stacks -> baseline.add(stacks.getFirst()));
        var remainderValues = new LinkedHashMap<String, JsonElement>();
        int checked = 0;
        for (int slot=0; slot<slots.size(); slot++) {
            if (slots.get(slot) == null) continue;
            for (var candidate : alternatives.get(slot)) {
                var inputStacks = new ArrayList<>(baseline); inputStacks.set(slot, candidate);
                var input = CraftingInput.of(width, height, inputStacks);
                d.check(recipe.matches(input, level), "classification alternative grid matches actual recipe " + id + " slot=" + slot);
                var remaining = recipe.getRemainingItems(input);
                boolean slotwise = remaining.size() == input.size();
                for (int i=0; i<input.size(); i++) {
                    var template = input.getItem(i).getItem().getCraftingRemainder();
                    var expected = template == null ? ItemStack.EMPTY : template.create();
                    var actual = remaining.get(i);
                    slotwise &= (expected.isEmpty() && actual.isEmpty()) || (expected.getCount() == actual.getCount() && ItemStack.isSameItemSameComponents(expected, actual));
                }
                d.check(slotwise, "actual recipe remainder equals per-slot item remainder " + id);
                for (var remainder : remaining) if (!remainder.isEmpty()) {
                    var encoded = encode(remainder); remainderValues.put(encoded.toString(), encoded);
                }
                checked++;
            }
        }
        boolean found = !remainderValues.isEmpty(); if (found) { positives++; positiveRecipes.add(id); }
        var result = new JsonObject(); result.addProperty("status", found ? "observed_present" : "no_remainder_observed");
        result.addProperty("candidate_stack_count", candidateCount); result.addProperty("rejected_default_stacks", rejectedDefaults); result.addProperty("checked_grids", checked);
        result.addProperty("implementation", recipe.getClass().getMethod("getRemainingItems", CraftingInput.class).getDeclaringClass().getName());
        var remainders = new JsonArray(); remainderValues.values().forEach(remainders::add); result.add("results", remainders); result.add("slot_alternatives", variantsJson);
        result.addProperty("limitations", "All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested.");
        d.log.add("CLASSIFICATION_REMAINDER " + id + " status=" + result.get("status") + " candidates=" + candidateCount + " grids=" + checked + " remainderKinds=" + remainderValues.size());
        return result;
    }
    private JsonObject fabricating(String id, FabricatingRecipe recipe) {
        var preview = recipe.getResultPreview();
        var actual = recipe.generateItemResult(level);
        var output = actual.resource().toStack((int)actual.amount());
        d.check(!output.isEmpty(), "classification Fabricator produced nonempty output " + id);
        boolean equipment = output.getItem() instanceof UpgradableEquipmentItem;
        d.check(equipment == (preview.getItem() instanceof UpgradableEquipmentItem), "Fabricator refresh branch item identity stable " + id);
        if (equipment) { refreshes++; refreshRecipes.add(id); }
        var result = new JsonObject(); result.addProperty("status", "executed"); result.addProperty("item_id", BuiltInRegistries.ITEM.getKey(output.getItem()).toString()); result.addProperty("upgrade_refresh", equipment);
        result.addProperty("components_changed", !ItemStack.isSameItemSameComponents(preview, output)); result.add("before", encode(preview)); result.add("after", encode(output));
        d.log.add("CLASSIFICATION_FABRICATOR " + id + " item=" + result.get("item_id") + " equipmentRefresh=" + equipment + " componentsChanged=" + result.get("components_changed"));
        return result;
    }
    private JsonElement encode(ItemStack stack) { return ItemStack.CODEC.encodeStart(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), stack).getOrThrow(); }
}
