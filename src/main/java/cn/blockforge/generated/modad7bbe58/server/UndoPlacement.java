package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.level.BlockEvent;

final class UndoPlacement {
    private UndoPlacement() { }

    static boolean tryPlace(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state,
                            UndoMaterials materials) {
        // Follow Forge's item-placement order: stage the change without neighbor/client updates,
        // let protection mods see the proposed block, then commit or roll back.
        if (level.captureBlockSnapshots || level.restoringBlockSnapshots) return false;
        BlockSnapshot previous = BlockSnapshot.create(level.dimension(), level, pos, Block.UPDATE_ALL);
        if (!previous.getState().isAir()) return false;
        BlockState support = placementSupport(level, pos);
        boolean committed = false;
        try {
            int snapshotIndex = level.capturedBlockSnapshots.size();
            level.captureBlockSnapshots = true;
            try {
                if (!level.setBlock(pos, state, Block.UPDATE_ALL)) return false;
            } finally {
                level.captureBlockSnapshots = false;
                level.capturedBlockSnapshots.subList(snapshotIndex, level.capturedBlockSnapshots.size()).clear();
            }
            if (NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(previous, support, player)).isCanceled()
                    || player.level() != level || !player.isAlive() || !player.getAbilities().mayBuild
                    || !level.mayInteract(player, pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || level.getBlockState(pos) != state) return false;
            if (!materials.consume(player)) return false;
            committed = true;
        } catch (RuntimeException e) {
            GeneratedMod.LOGGER.warn("连锁撤回在放置方块 {} 时被中断。", pos, e);
        } finally {
            // If a callback replaced the staged block, leave its own change alone.
            if (!committed && level.getBlockState(pos) == state) {
                level.restoringBlockSnapshots = true;
                try {
                    previous.restore(Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                } finally {
                    level.restoringBlockSnapshots = false;
                }
            }
        }
        if (!committed) return false;
        level.markAndNotifyBlock(pos, level.getChunkAt(pos), previous.getState(), state, Block.UPDATE_ALL, 512);
        return true;
    }

    private static BlockState placementSupport(ServerLevel level, BlockPos pos) {
        for (Direction face : Direction.values()) {
            BlockPos adjacent = pos.relative(face.getOpposite());
            if (!level.hasChunkAt(adjacent)) continue;
            BlockState support = level.getBlockState(adjacent);
            if (support.isFaceSturdy(level, adjacent, face)) return support;
        }
        return Blocks.AIR.defaultBlockState();
    }
}
