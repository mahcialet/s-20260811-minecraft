package dev.marmite.hammercompat.tests;

import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import pro.mikey.justhammers.HammerItem;

@Mod("hammer_compat_tests")
public final class HammerRuntimeTests {
    private static final BlockPos CENTER = new BlockPos(8, 100, 8);
    private static final AABB ARENA = new AABB(CENTER).inflate(7);
    private static final boolean BASELINE = Boolean.getBoolean("hammercompat.baseline");

    private final List<ItemEntity> drops = new ArrayList<>();
    private final List<ExperienceOrb> experience = new ArrayList<>();
    private int assertions;
    private BlockPos protectedBlock;
    private boolean cancellationSeen;

    public HammerRuntimeTests() {
        NeoForge.EVENT_BUS.addListener(this::started);
        NeoForge.EVENT_BUS.addListener(this::protectBlock);
        NeoForge.EVENT_BUS.addListener(this::recordDrops);
    }

    private void started(ServerStartedEvent event) {
        try {
            run(event.getServer().overworld());
            String result = "PASS assertions=" + assertions;
            Files.writeString(Path.of("compat-test-result.txt"), result + "\n");
            System.out.println(result);
        } catch (Exception | AssertionError failure) {
            throw new AssertionError("Hammer compatibility tests failed", failure);
        } finally {
            event.getServer().halt(false);
        }
    }

    private void run(ServerLevel level) {
        check(ModList.get().isLoaded("justhammers_material_compat") != BASELINE, "Expected mod set");
        var player = new MiningPlayer(level);
        player.setGameMode(GameType.SURVIVAL);
        int hammers = 0;
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof HammerItem)) {
                continue;
            }
            hammers++;
            String id = BuiltInRegistries.ITEM.getKey(item).getPath();
            int width = id.contains("reinforced") || id.contains("destructor") ? 5 : 3;
            int depth = id.contains("destructor") ? 5 : id.contains("impact") ? 3 : 1;
            for (Block block : List.of(Blocks.STONE, Blocks.GRAVEL, Blocks.DIRT, Blocks.OAK_LOG, Blocks.OAK_PLANKS)) {
                var stack = new ItemStack(item);
                player.setItemSlot(EquipmentSlot.MAINHAND, stack);
                boolean eligible = block == Blocks.STONE || !BASELINE;
                var state = block.defaultBlockState();
                var tool = stack.get(DataComponents.TOOL);
                check(tool.isCorrectForDrops(state) == eligible, id + " correct tool for " + block);
                float expectedSpeed = eligible ? stack.getDestroySpeed(Blocks.STONE.defaultBlockState()) : tool.defaultMiningSpeed();
                check(stack.getDestroySpeed(state) == expectedSpeed, id + " mining speed for " + block);

                reset(level);
                for (var pos : BlockPos.betweenClosed(CENTER.offset(-3, -5, -3), CENTER.offset(3, 0, 3))) {
                    level.setBlockAndUpdate(pos, state);
                }
                check(player.gameMode.destroyBlock(CENTER), id + " center break for " + block);
                int removed = 0;
                for (var pos : BlockPos.betweenClosed(CENTER.offset(-3, -5, -3), CENTER.offset(3, 0, 3))) {
                    boolean inside = Math.abs(pos.getX() - CENTER.getX()) <= width / 2
                        && Math.abs(pos.getZ() - CENTER.getZ()) <= width / 2
                        && CENTER.getY() - pos.getY() < depth;
                    boolean shouldBreak = pos.equals(CENTER) || (eligible && inside);
                    check(level.isEmptyBlock(pos) == shouldBreak, id + " area for " + block + " at " + pos);
                    if (shouldBreak) {
                        removed++;
                    }
                }
                check(stack.getDamageValue() == removed, id + " durability for " + block);
                var expectedDrop = block == Blocks.STONE ? Items.COBBLESTONE : block.asItem();
                int droppedCount = drops.stream()
                    .filter(entity -> entity.getItem().is(expectedDrop) ||
                        (block == Blocks.GRAVEL && entity.getItem().is(Items.FLINT)))
                    .mapToInt(entity -> entity.getItem().getCount()).sum();
                check(droppedCount == removed, id + " drops for " + block + ": " + droppedCount + "/" + removed);
            }
        }
        check(hammers == 25, "Expected 25 built-in hammers");
        check(new ItemStack(Items.IRON_PICKAXE).getDestroySpeed(Blocks.DIRT.defaultBlockState()) == 1, "Vanilla pickaxe");
        check(new ItemStack(Items.IRON_AXE).getDestroySpeed(Blocks.OAK_LOG.defaultBlockState()) == 6, "Vanilla axe");
        check(new ItemStack(Items.IRON_SHOVEL).getDestroySpeed(Blocks.DIRT.defaultBlockState()) == 6, "Vanilla shovel");
        checkSpecialCases(level, player);
    }

    private void checkSpecialCases(ServerLevel level, MiningPlayer player) {
        BlockPos neighbor = CENTER.east();
        var stoneHammer = hammer("stone_hammer");
        var diamondHammer = hammer("diamond_hammer");

        reset(level);
        level.setBlockAndUpdate(CENTER, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(neighbor, Blocks.DIAMOND_ORE.defaultBlockState());
        player.setItemSlot(EquipmentSlot.MAINHAND, stoneHammer);
        player.gameMode.destroyBlock(CENTER);
        check(level.getBlockState(neighbor).is(Blocks.DIAMOND_ORE), "Tier gate for adjacent ore");
        check(experience.isEmpty(), "No XP from tier-gated ore");
        check(!stoneHammer.isCorrectToolForDrops(Blocks.DIAMOND_ORE.defaultBlockState()), "Tier gate for center ore");

        level.setBlockAndUpdate(CENTER, Blocks.STONE.defaultBlockState());
        player.setItemSlot(EquipmentSlot.MAINHAND, diamondHammer);
        player.gameMode.destroyBlock(CENTER);
        check(level.isEmptyBlock(neighbor), "Diamond hammer breaks adjacent diamond ore");
        check(!experience.isEmpty(), "Adjacent diamond ore yields XP");

        reset(level);
        Block material = BASELINE ? Blocks.STONE : Blocks.DIRT;
        level.setBlockAndUpdate(CENTER, material.defaultBlockState());
        level.setBlockAndUpdate(neighbor, material.defaultBlockState());
        player.setShiftKeyDown(true);
        player.gameMode.destroyBlock(CENTER);
        player.setShiftKeyDown(false);
        check(level.isEmptyBlock(CENTER) && level.getBlockState(neighbor).is(material), "Shift disables area");

        level.setBlockAndUpdate(CENTER, material.defaultBlockState());
        protectedBlock = neighbor;
        player.gameMode.destroyBlock(CENTER);
        protectedBlock = null;
        check(cancellationSeen && level.getBlockState(neighbor).is(material), "Area protection cancellation");

        level.setBlockAndUpdate(CENTER, material.defaultBlockState());
        level.setBlockAndUpdate(CENTER.west(), Blocks.CHEST.defaultBlockState());
        level.setBlockAndUpdate(CENTER.north(), Blocks.BEDROCK.defaultBlockState());
        level.setBlockAndUpdate(CENTER.south(), Blocks.COARSE_DIRT.defaultBlockState());
        player.gameMode.destroyBlock(CENTER);
        check(level.getBlockEntity(CENTER.west()) != null, "Block entity excluded from area");
        check(level.getBlockState(CENTER.north()).is(Blocks.BEDROCK), "Bedrock excluded from area");
        check(level.getBlockState(CENTER.south()).is(Blocks.COARSE_DIRT), "Just Hammers exclusion tag");

        level.setBlockAndUpdate(CENTER, material.defaultBlockState());
        level.setBlockAndUpdate(neighbor, material.defaultBlockState());
        diamondHammer.setDamageValue(diamondHammer.getMaxDamage() - 1);
        check(diamondHammer.getDestroySpeed(material.defaultBlockState()) < 0, "One remaining durability stops mining");
        ((HammerItem) diamondHammer.getItem()).causeAoe(level, CENTER, level.getBlockState(CENTER), diamondHammer, player);
        check(level.getBlockState(neighbor).is(material) && diamondHammer.getDamageValue() == diamondHammer.getMaxDamage() - 1,
            "Area stops at one remaining durability");

        reset(level);
        level.setBlockAndUpdate(CENTER, material.defaultBlockState());
        level.setBlockAndUpdate(neighbor, material.defaultBlockState());
        player.setGameMode(GameType.CREATIVE);
        player.gameMode.destroyBlock(CENTER);
        check(level.isEmptyBlock(CENTER) && level.isEmptyBlock(neighbor), "Creative area");
        check(diamondHammer.getDamageValue() == diamondHammer.getMaxDamage() - 1, "Creative preserves durability");
        check(drops.isEmpty(), "Creative has no drops");
    }

    private void protectBlock(BreakBlockEvent event) {
        if (event.getPos().equals(protectedBlock)) {
            cancellationSeen = true;
            event.setCanceled(true);
        }
    }

    private static ItemStack hammer(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("justhammers", name)));
    }

    private void recordDrops(EntityJoinLevelEvent event) {
        if (!ARENA.contains(event.getEntity().position())) {
            return;
        }
        if (event.getEntity() instanceof ItemEntity item) {
            drops.add(item);
        } else if (event.getEntity() instanceof ExperienceOrb orb) {
            experience.add(orb);
        }
    }

    private void reset(ServerLevel level) {
        for (var pos : BlockPos.betweenClosed(CENTER.offset(-3, -5, -3), CENTER.offset(3, 0, 3))) {
            level.removeBlock(pos, false);
        }
        drops.forEach(Entity::discard);
        drops.clear();
        experience.forEach(Entity::discard);
        experience.clear();
    }

    private void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
        assertions++;
    }

    private static final class MiningPlayer extends FakePlayer {
        private MiningPlayer(ServerLevel level) {
            super(level, new GameProfile(UUID.randomUUID(), "HammerTester"));
        }

        @Override
        public BlockHitResult pick(double range, float partialTick, boolean includeFluids) {
            return new BlockHitResult(Vec3.atCenterOf(CENTER), Direction.UP, CENTER, false);
        }
    }
}
