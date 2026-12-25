package dev.marmite.sifting;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.DirectionalBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

@EventBusSubscriber(modid = SiftingMod.ID)
public final class SiftingRuntimeChecks {
    @SubscribeEvent
    public static void check(ServerStartedEvent event) {
        var server = event.getServer();
        var level = server.overworld();
        try {
            var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.parse("createsifter:main"));
            require(tab != null, "Create Sifting creative tab is registered");
            tab.buildContents(new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, false, level.registryAccess()));
            var searchable = tab.getSearchTabDisplayItems();
            var sifterItems = BuiltInRegistries.ITEM.entrySet().stream()
                .filter(entry -> entry.getKey().identifier().getNamespace().equals("createsifter"))
                .map(java.util.Map.Entry::getValue).toList();
            require(!sifterItems.isEmpty(), "Sifter items registered");
            require(sifterItems.stream().allMatch(item -> searchable.stream().anyMatch(stack -> stack.is(item))),
                "Every Sifter item is visible to creative search and JEI");
            var recipe = server.getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.id().identifier().equals(Identifier.parse("createsifter:sifting/gravel_andesite")))
                .map(holder -> (SiftingRecipe) holder.value()).findFirst().orElseThrow();
            require(recipe.processingTime() == 500, "Upstream gravel processing time");
            ItemStack mesh = recipe.mesh().create();
            SiftingRecipe.Input input = new SiftingRecipe.Input(new ItemStack(Items.GRAVEL), mesh, false, false);
            require(recipe.matches(input, level), "Dry gravel with andesite mesh");
            require(!recipe.matches(new SiftingRecipe.Input(input.material(), mesh, true, false), level), "Wet gravel rejected");
            require(!recipe.matches(new SiftingRecipe.Input(input.material(), new ItemStack(Items.STRING), false, false), level),
                "Wrong mesh rejected");
            var random = RandomSource.create(1729);
            int flint = 0;
            for (int attempt = 0; attempt < 1000; attempt++) {
                if (recipe.roll(random).stream().anyMatch(stack -> stack.is(Items.FLINT))) {
                    flint++;
                }
            }
            require(flint > 430 && flint < 570, "Gravel flint chance remains 50 percent");

            BlockPos pos = new BlockPos(0, 200, 0);
            level.getChunkAt(pos);
            level.removeBlock(pos, false);
            level.removeBlock(pos.below(), false);
            level.setBlock(pos, SiftingMod.SIFTER.get().defaultBlockState(), Block.UPDATE_ALL);
            require(level.getBlockEntity(pos) instanceof SifterEntity, "Sifter block entity registered");
            var sifter = (SifterEntity) level.getBlockEntity(pos);
            var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            CompoundTag fixture = new CompoundTag();
            fixture.store("Inventory", ItemStack.OPTIONAL_CODEC.listOf(), ops, List.of(ItemStack.EMPTY, mesh));
            sifter.read(fixture, level.registryAccess(), false);
            try (var transaction = Transaction.openRoot()) {
                require(sifter.automation().insert(0, ItemResource.of(Items.GRAVEL), 2, transaction) == 2, "Automation inserts input");
                require(sifter.automation().extract(0, ItemResource.of(Items.GRAVEL), 2, transaction) == 0,
                    "Automation cannot extract input");
                transaction.commit();
            }
            sifter.tick();
            require(sifter.automation().getAmountAsLong(0) == 2, "No processing at zero RPM");
            CompoundTag saved = new CompoundTag();
            sifter.write(saved, level.registryAccess(), false);
            sifter.read(new CompoundTag(), level.registryAccess(), false);
            sifter.read(saved, level.registryAccess(), false);
            require(sifter.automation().getAmountAsLong(0) == 2 && sifter.automation().getAmountAsLong(1) == 1,
                "Input and mesh persist in NBT");
            CompoundTag legacy = new CompoundTag();
            CompoundTag legacyMesh = new CompoundTag();
            CompoundTag legacyStack = new CompoundTag();
            legacyStack.store(ItemStack.MAP_CODEC, ops, mesh);
            legacyStack.putInt("Slot", 0);
            ListTag legacyItems = new ListTag();
            legacyItems.add(legacyStack);
            legacyMesh.put("Items", legacyItems);
            legacy.put("MeshInventory", legacyMesh);
            sifter.read(legacy, level.registryAccess(), false);
            require(sifter.automation().getAmountAsLong(1) == 1, "Legacy mesh inventory migrates");
            sifter.read(saved, level.registryAccess(), false);

            BlockPos motorPos = pos.below();
            var motorBlock = BuiltInRegistries.BLOCK.getValue(Identifier.parse("create:creative_motor"));
            level.setBlock(motorPos, motorBlock.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.UP),
                Block.UPDATE_ALL);
            var motor = (KineticBlockEntity) level.getBlockEntity(motorPos);
            for (int tick = 0; tick < 4; tick++) {
                motor.tick();
                sifter.tick();
            }
            require(sifter.getSpeed() != 0, "Create shaft drives sifter");
            for (int tick = 0; tick < 600 && sifter.automation().getAmountAsLong(0) == 2; tick++) {
                motor.tick();
                sifter.tick();
            }
            require(sifter.automation().getAmountAsLong(0) == 1, "Powered sifter consumes one input per cycle");
            BlockPos brassPos = pos.east(5);
            level.removeBlock(brassPos, false);
            level.removeBlock(brassPos.below(), false);
            level.setBlock(brassPos, SiftingMod.BRASS.get().defaultBlockState(), Block.UPDATE_ALL);
            var brass = (SifterEntity) level.getBlockEntity(brassPos);
            fixture.store("Inventory", ItemStack.OPTIONAL_CODEC.listOf(), ops, List.of(new ItemStack(Items.GRAVEL, 9), mesh));
            brass.read(fixture, level.registryAccess(), false);
            level.setBlock(brassPos.below(), motorBlock.defaultBlockState().setValue(DirectionalBlock.FACING, Direction.UP),
                Block.UPDATE_ALL);
            var brassMotor = (KineticBlockEntity) level.getBlockEntity(brassPos.below());
            level.setBlock(brassPos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            for (int tick = 0; tick < 80; tick++) {
                brassMotor.tick();
                brass.tick();
            }
            require(brass.getSpeed() != 0 && brass.automation().getAmountAsLong(0) == 9,
                "Redstone stops powered Brass Sifter");
            level.removeBlock(brassPos.east(), false);
            for (int tick = 0; tick < 600 && brass.automation().getAmountAsLong(0) == 9; tick++) {
                brassMotor.tick();
                brass.tick();
            }
            require(brass.automation().getAmountAsLong(0) == 1, "Brass resumes and processes eight inputs");
            Files.writeString(Path.of("sifting-smoke-result.txt"), "PASS\n");
        } catch (Exception exception) {
            throw new IllegalStateException("Create Sifting runtime checks failed", exception);
        } finally {
            server.halt(false);
        }
    }

    private static void require(boolean condition, String description) {
        if (!condition) {
            throw new IllegalStateException(description);
        }
    }
}
