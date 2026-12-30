package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import cn.blockforge.generated.modad7bbe58.UndoNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class ChainUndo {
    // Matches OneKeyMiner's upper chain limit.
    private static final int MAX_BLOCKS = 10_241; // derived blocks plus the origin
    private static final int MAX_PENDING_ORIGINS = 256;
    private static final int ORIGIN_LIFETIME_TICKS = 8;
    private static final String MSG = "msg.onekeyminer_addons.undo.";

    // Only accessed on the logical server thread. Never persisted to disk.
    private static final Map<UUID, Map<BreakPosition, BreakRecord>> ORIGINS = new HashMap<>();
    private static final Map<UUID, Mining> ACTIVE = new HashMap<>();
    private static final Map<UUID, Undo> LATEST = new HashMap<>();
    private static volatile boolean available;

    private ChainUndo() { }

    static boolean isAvailable() {
        return available;
    }

    static void disable() {
        available = false;
    }

    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> available = ModList.get().isLoaded("onekeyminer") && MiningEventsBridge.install());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!available || !(event.getPlayer() instanceof ServerPlayer player) || player instanceof FakePlayer
                || !(event.getLevel() instanceof ServerLevel level) || player.level() != level
                || !level.getServer().isSameThread() || !canBuild(player)) return;
        BlockPos pos = event.getPos().immutable();
        UUID owner = player.getUUID();
        boolean eligible = !player.isCreative() && eligible(level, pos, event.getState());
        int tick = level.getServer().getTickCount();
        Mining mining = ACTIVE.get(owner);
        if (mining != null && mining.level == level) {
            if (eligible && (mining.breaks.containsKey(pos) || mining.breaks.size() < MAX_BLOCKS)) {
                mining.breaks.put(pos, new BreakRecord(event, tick));
            } else {
                mining.breaks.remove(pos);
            }
            return;
        }

        // OneKeyMiner queues a task after the origin break; keep the origin across tick boundaries.
        Map<BreakPosition, BreakRecord> origins = ORIGINS.computeIfAbsent(owner, ignored -> new HashMap<>());
        BreakPosition key = new BreakPosition(level, pos);
        if (eligible && (origins.containsKey(key) || origins.size() < MAX_PENDING_ORIGINS)) {
            origins.put(key, new BreakRecord(event, tick));
        } else {
            origins.remove(key);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void observeDrops(BlockDropsEvent event) {
        if (!available || !(event.getBreaker() instanceof ServerPlayer player)) return;
        ServerLevel level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!level.getServer().isSameThread() || player.level() != level) return;
        UUID owner = player.getUUID();
        Mining mining = ACTIVE.get(owner);
        BreakRecord breaking;
        if (mining != null && mining.level == level) {
            breaking = mining.breaks.get(pos);
        } else {
            Map<BreakPosition, BreakRecord> origins = ORIGINS.get(owner);
            breaking = origins == null ? null : origins.get(new BreakPosition(level, pos));
        }
        if (breaking == null || breaking.event.getState() != event.getState() || breaking.event.isCanceled()
                || !emptyAt(level, pos)) return;
        if (breaking.dropCalls++ == 0) {
            breaking.dropEvent = event;
            breaking.materials = UndoMaterials.fromDrops(event.getDrops().stream().map(ItemEntity::getItem).toList());
        } else {
            // Do not try to account for a non-standard break that runs the drop path more than once.
            breaking.materials = null;
        }
    }

    static void beforeMining(ServerPlayer player, ServerLevel level, BlockPos origin) {
        UUID owner = player.getUUID();
        ACTIVE.remove(owner);
        if (!available || player instanceof FakePlayer || player.level() != level) return;
        Map<BreakPosition, BreakRecord> origins = ORIGINS.get(owner);
        BreakRecord first = origins == null ? null : origins.remove(new BreakPosition(level, origin));
        // An origin already removed by vanilla is absent from the post event's successful targets.
        if (!emptyAt(level, origin)) first = null;
        ACTIVE.put(owner, new Mining(level, origin.immutable(), first, new HashMap<>()));
    }

    static void afterMining(ServerPlayer player, ServerLevel level, BlockPos origin, List<?> mined) {
        UUID owner = player.getUUID();
        Mining mining = ACTIVE.remove(owner);
        if (mining == null || mining.level != level || !mining.origin.equals(origin) || mined.isEmpty()) return;
        // Even an unsupported chain replaces the prior one. Never walk back to an older chain.
        LATEST.remove(owner);
        if (!canBuild(player) || player.level() != level || player.connection == null
                || !UndoNetwork.isSupported(player.connection)) return;
        List<Restorable> blocks = new ArrayList<>();
        addRestorable(blocks, level, mining.origin, mining.first);
        for (Object value : mined) {
            if (!(value instanceof BlockPos pos)) continue;
            addRestorable(blocks, level, pos, mining.breaks.remove(pos));
        }
        if (!blocks.isEmpty()) LATEST.put(owner, new Undo(level, List.copyOf(blocks)));
    }

    private static void addRestorable(List<Restorable> blocks, ServerLevel level, BlockPos pos, BreakRecord breaking) {
        if (breaking == null || breaking.materials == null || breaking.event.isCanceled()
                || breaking.dropEvent.isCanceled() || breaking.dropEvent.getDroppedExperience() != 0
                || !emptyAt(level, pos) || blocks.size() >= MAX_BLOCKS) return;
        blocks.add(new Restorable(pos.immutable(), breaking.event.getState(), breaking.materials));
    }

    public static void rewind(ServerPlayer player) {
        UUID owner = player.getUUID();
        if (!available) {
            feedback(player, "unsupported");
            return;
        }
        if (!canBuild(player)) {
            feedback(player, "mode");
            return;
        }
        Undo undo = LATEST.get(owner);
        if (undo == null) {
            feedback(player, "missing");
            return;
        }
        if (player.level() != undo.level) {
            feedback(player, "dimension");
            return;
        }

        // Consume this record before any callbacks run. One attempt, with a result for every block.
        LATEST.remove(owner);
        int restored = 0;
        int missing = 0;
        for (Restorable block : undo.blocks) {
            if (!canPlace(player, undo.level, block)) continue;
            if (!block.materials.hasMaterials(player)) {
                missing++;
                continue;
            }
            if (UndoPlacement.tryPlace(player, undo.level, block.pos, block.state, block.materials)) restored++;
        }
        player.inventoryMenu.broadcastChanges();
        player.sendSystemMessage(Component.translatable(MSG + "result", restored, missing,
                undo.blocks.size() - restored - missing));
    }

    private static void feedback(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable(MSG + key));
    }

    private static boolean eligible(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        Class<?> type = block.getClass();
        // Only restore simple vanilla cubes and explicitly supported ores without experience.
        boolean simple = type == Block.class || type == RotatedPillarBlock.class || type == GrassBlock.class
                || type == GlazedTerracottaBlock.class || type == StainedGlassBlock.class || isRawOre(block);
        return simple
                && block != Blocks.GILDED_BLACKSTONE
                && "minecraft".equals(BuiltInRegistries.BLOCK.getKey(block).getNamespace())
                && !state.isAir() && !state.hasBlockEntity() && level.getBlockEntity(pos) == null
                && state.getFluidState().isEmpty() && state.getDestroySpeed(level, pos) >= 0
                && state.isCollisionShapeFullBlock(level, pos)
                && block.asItem() instanceof BlockItem item && item.getBlock() == block;
    }

    private static boolean isRawOre(Block block) {
        return block == Blocks.IRON_ORE || block == Blocks.DEEPSLATE_IRON_ORE
                || block == Blocks.COPPER_ORE || block == Blocks.DEEPSLATE_COPPER_ORE
                || block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE;
    }

    private static boolean emptyAt(ServerLevel level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockState(pos).isAir()
                && level.getFluidState(pos).isEmpty() && level.getBlockEntity(pos) == null;
    }

    static boolean canPlace(ServerPlayer player, ServerLevel level, Restorable block) {
        BlockPos pos = block.pos;
        return player.level() == level && canBuild(player) && level.isInWorldBounds(pos)
                && level.mayInteract(player, pos) && level.getWorldBorder().isWithinBounds(pos)
                && emptyAt(level, pos) && block.state.canSurvive(level, pos)
                && level.isUnobstructed(block.state, pos, CollisionContext.of(player));
    }

    private static boolean canBuild(ServerPlayer player) {
        return player.isAlive() && player.getAbilities().mayBuild && !player.isSpectator();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTick(ServerTickEvent.Post event) {
        int tick = event.getServer().getTickCount();
        ORIGINS.values().removeIf(origins -> {
            origins.values().removeIf(record -> tick - record.tick >= ORIGIN_LIFETIME_TICKS);
            return origins.isEmpty();
        });
        ACTIVE.clear();
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID owner = event.getEntity().getUUID();
        ORIGINS.remove(owner);
        ACTIVE.remove(owner);
        LATEST.remove(owner);
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        ORIGINS.clear();
        ACTIVE.clear();
        LATEST.clear();
    }

    private record BreakPosition(ServerLevel level, BlockPos pos) { }

    private static final class BreakRecord {
        final BlockEvent.BreakEvent event;
        final int tick;
        int dropCalls;
        BlockDropsEvent dropEvent;
        UndoMaterials materials;

        BreakRecord(BlockEvent.BreakEvent event, int tick) {
            this.event = event;
            this.tick = tick;
        }
    }

    private record Mining(ServerLevel level, BlockPos origin, BreakRecord first, Map<BlockPos, BreakRecord> breaks) { }
    record Restorable(BlockPos pos, BlockState state, UndoMaterials materials) { }
    private record Undo(ServerLevel level, List<Restorable> blocks) { }
}
