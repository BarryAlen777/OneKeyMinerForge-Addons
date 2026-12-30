package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Reuses scratch space between scans. Each caller thread needs its own instance. */
public final class LocalScan {
    private static final int HARD_CAP = PreviewCompat.MAX_POSITIONS;
    private final long[] queue = new long[HARD_CAP + 32];
    private final long[] keys = new long[HARD_CAP];
    private final LongSet visited = new LongSet();
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

    public List<BlockPos> scan(Level level, BlockPos root, boolean interact, int max, int depth, boolean diagonal) {
        max = Math.min(max, HARD_CAP);
        BlockState origin = level.getBlockState(root);
        if (origin.isAir() || (interact && !isInteractable(origin))) return List.of();
        Block expected = origin.getBlock();
        final int rootX = root.getX(), rootY = root.getY(), rootZ = root.getZ();
        final int neighbourCount = diagonal ? FloodFillCore.NX.length : 6;
        int found = FloodFillCore.floodFill(rootX, rootY, rootZ, max, depth, neighbourCount,
                (x, y, z) -> {
                    cursor.set(x, y, z);
                    if (!level.hasChunkAt(cursor)) return false;
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir() || state.getBlock() != expected) return false;
                    return !interact || isInteractable(state);
                },
                queue, visited, keys);
        if (found <= 0) return List.of();
        List<BlockPos> out = new ArrayList<>(found);
        for (int i = 0; i < found; i++) {
            long key = keys[i];
            out.add(new BlockPos(PackedPos.unpackX(key), PackedPos.unpackY(key), PackedPos.unpackZ(key)));
        }
        return Collections.unmodifiableList(out);
    }

    private static boolean isInteractable(BlockState state) {
        var id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String path = id == null ? "" : id.getPath();
        return state.hasBlockEntity() || path.endsWith("door") || path.endsWith("trapdoor")
                || path.endsWith("gate") || path.endsWith("button") || path.endsWith("lever")
                || path.endsWith("chest") || path.endsWith("barrel") || path.endsWith("furnace");
    }
}
