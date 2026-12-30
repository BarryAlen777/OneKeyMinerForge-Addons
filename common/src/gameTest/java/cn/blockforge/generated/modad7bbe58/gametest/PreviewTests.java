package cn.blockforge.generated.modad7bbe58.gametest;

import cn.blockforge.generated.modad7bbe58.client.LocalScan;
import cn.blockforge.generated.modad7bbe58.client.MergedOutline;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public final class PreviewTests {
    private static final LocalScan SCANNER = new LocalScan();
    private static final BlockPos ROOT = new BlockPos(1, 1, 1);

    public static void connected(GameTestHelper test) {
        test.setBlock(ROOT, Blocks.IRON_ORE);
        test.setBlock(ROOT.east(), Blocks.IRON_ORE);
        test.setBlock(ROOT.east(2), Blocks.STONE);
        test.setBlock(ROOT.east(3), Blocks.IRON_ORE);
        var result = expect(test, false, 16, 8, false, ROOT, ROOT.east());
        var outline = MergedOutline.get(result);
        if (outline.core().length != 12 * 6) test.fail(net.minecraft.network.chat.Component.literal("Adjacent cubes must merge into a 12-edge outline"));
        test.setBlock(ROOT.east(), Blocks.AIR);
        expect(test, false, 16, 8, false, ROOT);
        test.succeed();
    }

    public static void diagonal(GameTestHelper test) {
        var corner = ROOT.offset(1, 1, 1);
        test.setBlock(ROOT, Blocks.GOLD_ORE);
        test.setBlock(corner, Blocks.GOLD_ORE);
        expect(test, false, 16, 3, false, ROOT);
        expect(test, false, 16, 2, true, ROOT);
        expect(test, false, 16, 3, true, ROOT, corner);
        test.succeed();
    }

    public static void limits(GameTestHelper test) {
        for (int i = 0; i < 4; i++) test.setBlock(ROOT.east(i), Blocks.COAL_ORE);
        expect(test, false, 2, 8, false, ROOT, ROOT.east());
        expect(test, false, 16, 2, false, ROOT, ROOT.east(), ROOT.east(2));
        test.succeed();
    }

    public static void interaction(GameTestHelper test) {
        test.setBlock(ROOT, Blocks.AIR);
        expect(test, false, 16, 8, false);
        test.setBlock(ROOT, Blocks.STONE);
        expect(test, true, 16, 8, false);
        test.setBlock(ROOT, Blocks.BARREL);
        test.setBlock(ROOT.east(), Blocks.BARREL);
        expect(test, true, 16, 8, false, ROOT, ROOT.east());
        test.succeed();
    }

    private static List<BlockPos> expect(GameTestHelper test, boolean interact, int max, int depth,
                                         boolean diagonal, BlockPos... expected) {
        var actual = SCANNER.scan(test.getLevel(), test.absolutePos(ROOT), interact, max, depth, diagonal);
        var positions = List.of(expected).stream().map(test::absolutePos).toList();
        if (actual.size() != positions.size() || !actual.containsAll(positions))
            test.fail(net.minecraft.network.chat.Component.literal("Expected " + positions + " but found " + actual));
        return actual;
    }
}
