package dev.marmite.sifting;

import com.simibubi.create.api.stress.BlockStressValues;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import java.util.Map;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(SiftingMod.ID)
public final class SiftingMod {
    static final String ID = "createsifter";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);

    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    static final net.neoforged.neoforge.registries.DeferredBlock<SifterBlock> SIFTER =
        BLOCKS.registerBlock("sifter", SifterBlock::new, properties -> properties.strength(2));
    static final net.neoforged.neoforge.registries.DeferredBlock<SifterBlock> BRASS =
        BLOCKS.registerBlock("brass_sifter", SifterBlock::new, properties -> properties.strength(2));
    static final java.util.function.Supplier<BlockEntityType<SifterEntity>> SIFTER_ENTITY =
        ENTITIES.register("sifter", () -> new BlockEntityType<>(SifterEntity::new, SIFTER.get()));
    static final java.util.function.Supplier<BlockEntityType<SifterEntity>> BRASS_ENTITY =
        ENTITIES.register("brass_sifter", () -> new BlockEntityType<>(SifterEntity::new, BRASS.get()));
    static final java.util.function.Supplier<RecipeType<SiftingRecipe>> SIFTING =
        TYPES.register("sifting", () -> RecipeType.simple(net.minecraft.resources.Identifier.fromNamespaceAndPath(ID, "sifting")));
    static final java.util.function.Supplier<RecipeSerializer<SiftingRecipe>> SERIALIZER =
        SERIALIZERS.register("sifting", SiftingRecipe::serializer);

    public SiftingMod(IEventBus bus) {
        Map<String, Integer> durability = Map.of("string", 8, "andesite", 16, "brass", 64, "sturdy", 64,
            "custom", 64, "advanced_brass", 256, "advanced_sturdy", 256, "advanced_custom", 256);
        ITEMS.registerSimpleBlockItem(SIFTER);
        ITEMS.registerSimpleBlockItem(BRASS);
        for (String mesh : new String[]{"string", "andesite", "zinc", "brass", "sturdy", "custom",
                                       "advanced_brass", "advanced_sturdy", "advanced_custom"}) {
            Integer uses = durability.get(mesh);
            ITEMS.registerItem(mesh + "_mesh", properties -> new MeshItem(properties, mesh.startsWith("advanced_")),
                properties -> uses == null ? properties.stacksTo(1) : properties.durability(uses).enchantable(20));
        }
        for (String material : new String[]{"dust", "crushed_basalt", "crushed_netherrack", "crushed_end_stone"}) {
            ITEMS.registerSimpleBlockItem(BLOCKS.registerSimpleBlock(material, properties -> properties.strength(1)));
        }
        for (String stone : new String[]{"blackstone", "andesite", "granite", "calcite", "diorite", "deepslate", "tuff", "basalt", "stone"}) {
            ITEMS.registerSimpleItem(stone + "_pebble");
        }
        for (String metal : new String[]{"aluminum", "copper", "gold", "iron", "lead", "nickel",
                                         "osmium", "platinum", "quicksilver", "silver", "tin", "uranium", "zinc"}) {
            ITEMS.registerSimpleItem("raw_" + metal + "_piece");
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.createsifter.main"))
            .icon(() -> SIFTER.get().asItem().getDefaultInstance())
            .displayItems((parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())))
            .build());
        TABS.register(bus);
        ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        bus.addListener(this::setup);
        bus.addListener(this::registerCapabilities);
        bus.addListener(ExternalAssets::addPack);
        NeoForge.EVENT_BUS.addListener(this::syncRecipes);
    }

    private void syncRecipes(OnDatapackSyncEvent event) {
        event.sendRecipes(SIFTING.get());
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, SIFTER_ENTITY.get(), (entity, side) -> entity.automation());
        event.registerBlockEntity(Capabilities.Item.BLOCK, BRASS_ENTITY.get(), (entity, side) -> entity.automation());
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(SIFTER.get(), () -> 4);
            BlockStressValues.IMPACTS.register(BRASS.get(), () -> 16);
        });
    }

}
