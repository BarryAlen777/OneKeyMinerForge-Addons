package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.util.math.BlockPos;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class OutlineTest {
    public static void main(String[] args) {
        BlockPos start = new BlockPos(-20000000, 64, 45);
        List<BlockPos> line = Arrays.asList(start, new BlockPos(-19999999, 64, 45));
        LegacyPreview.accept(line);
        line.set(1, start);
        MergedOutline.Data box = LegacyPreview.outline();
        if (box.core.length != 12 * 6 || box.ox != -20000000 || box.oy != 64 || box.oz != 45)
            throw new AssertionError("Adjacent blocks must share one camera-relative box");
        int longEdges = 0;
        for (int i = 0; i < box.core.length; i += 6) {
            if (Math.abs(box.core[i] - box.core[i + 3]) == 2) longEdges++;
        }
        if (longEdges != 4) throw new AssertionError("Unmerged seams");
        LegacyPreview.update(null);
        if (LegacyPreview.outline().core.length != 0) throw new AssertionError("Stale cache after disconnect");
        LegacyPreview.accept(Collections.singletonList(start));
        if (LegacyPreview.outline().core.length != 0)
            throw new AssertionError("Single target retained a stale chain");
    }
}
