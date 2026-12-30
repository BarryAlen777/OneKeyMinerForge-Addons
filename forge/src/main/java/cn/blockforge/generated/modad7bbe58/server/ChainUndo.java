package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import cn.blockforge.generated.modad7bbe58.UndoNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class ChainUndo {
    // Matches OneKeyMiner's upper chain limit.
    private static final int MAX_BLOCKS = 10_240;
    private static final int MAX_ORIGINS_PER_TICK = 256;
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

    @Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Setup {
        private Setup() { }

        @SubscribeEvent
        public static void onCommonSetup(FMLCommonSetupEvent event) {
            event.enqueueWork(() -> available = ModList.get().isLoaded("onekeyminer") && MiningEventsBridge.install());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!available || !(event.getPlayer() instanceof ServerPlayer player) || player instanceof FakePlayer
                || !(event.getWorld() instanceof ServerLevel level) || player.level != level
                || !level.getServer().isSameThread() || !canBuild(player)) return;
        BlockPos pos = event.getPos().immutable();
        UUID owner = player.getUUID();
        boolean eligible = !player.isCreative() && eligible(level, pos, event.getState(), event.getExpToDrop());
        Mining mining = ACTIVE.get(owner);
        if (mining != null && mining.level == level) {
            if (eligible && (mining.breaks.containsKey(pos) || mining.breaks.size() < MAX_BLOCKS)) {
                mining.breaks.put(pos, new BreakRecord(event));
            } else {
                mining.breaks.remove(pos);
            }
            return;
        }

        // The first block is broken before OneKeyMiner processes its queue at tick end.
        Map<BreakPosition, BreakRecord> origins = ORIGINS.computeIfAbsent(owner, ignored -> new HashMap<>());
        BreakPosition key = new BreakPosition(level, pos);
        if (eligible && (origins.containsKey(key) || origins.size() < MAX_ORIGINS_PER_TICK)) {
            origins.put(key, new BreakRecord(event));
        } else {
            origins.remove(key);
        }
    }

    public static void observeDrops(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state,
                                    List<ItemStack> drops) {
        if (!available || !level.getServer().isSameThread()) return;
        UUID owner = player.getUUID();
        Mining mining = ACTIVE.get(owner);
        BreakRecord breaking;
        if (mining != null && mining.level == level) {
            breaking = mining.breaks.get(pos);
        } else {
            Map<BreakPosition, BreakRecord> origins = ORIGINS.get(owner);
            breaking = origins == null ? null : origins.get(new BreakPosition(level, pos));
        }
        if (breaking == null || breaking.event.getState() != state || breaking.event.isCanceled()
                || breaking.event.getExpToDrop() != 0 || !emptyAt(level, pos)) return;
        if (breaking.dropCalls++ == 0) {
            breaking.materials = UndoMaterials.fromDrops(drops);
        } else {
            // Do not try to account for a non-standard break that runs the drop path more than once.
            breaking.materials = null;
        }
    }

    static void beforeMining(ServerPlayer player, ServerLevel level, BlockPos origin) {
        UUID owner = player.getUUID();
        ACTIVE.remove(owner);
        if (!available || player instanceof FakePlayer || player.level != level) return;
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
        if (!canBuild(player) || player.level != level || player.connection == null
                || !UndoNetwork.isSupported(player.connection.connection)) return;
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
                || breaking.event.getExpToDrop() != 0 || !emptyAt(level, pos) || blocks.size() >= MAX_BLOCKS) return;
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
        if (player.level != undo.level) {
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
        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(MSG + "result", restored, missing,
                undo.blocks.size() - restored - missing), false);
    }

    private static void feedback(ServerPlayer player, String key) {
        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(MSG + key), false);
    }

    private static boolean eligible(ServerLevel level, BlockPos pos, BlockState state, int experience) {
        Block block = state.getBlock();
        Class<?> type = block.getClass();
        // Only restore simple vanilla cubes and explicitly supported ores without experience.
        boolean simple = type == Block.class || type == RotatedPillarBlock.class || type == GrassBlock.class
                || type == GlazedTerracottaBlock.class || type == StainedGlassBlock.class || isRawOre(block);
        return simple && experience == 0
                && block != Blocks.GILDED_BLACKSTONE
                && "minecraft".equals(Registry.BLOCK.getKey(block).getNamespace())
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
        return player.level == level && canBuild(player) && level.isInWorldBounds(pos)
                && level.mayInteract(player, pos) && level.getWorldBorder().isWithinBounds(pos)
                && emptyAt(level, pos) && block.state.canSurvive(level, pos)
                && level.isUnobstructed(block.state, pos, CollisionContext.of(player));
    }

    private static boolean canBuild(ServerPlayer player) {
        return player.isAlive() && player.getAbilities().mayBuild && !player.isSpectator();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ORIGINS.clear();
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
        int dropCalls;
        UndoMaterials materials;

        BreakRecord(BlockEvent.BreakEvent event) {
            this.event = event;
        }
    }

    private record Mining(ServerLevel level, BlockPos origin, BreakRecord first, Map<BlockPos, BreakRecord> breaks) { }
    record Restorable(BlockPos pos, BlockState state, UndoMaterials materials) { }
    private record Undo(ServerLevel level, List<Restorable> blocks) { }
}
