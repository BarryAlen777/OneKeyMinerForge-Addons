package cn.blockforge.generated.modad7bbe58.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public final class FabricPreviewTests implements FabricGameTest {
    @GameTest(template = EMPTY_STRUCTURE)
    public void connected(GameTestHelper test) { PreviewTests.connected(test); }

    @GameTest(template = EMPTY_STRUCTURE)
    public void diagonal(GameTestHelper test) { PreviewTests.diagonal(test); }

    @GameTest(template = EMPTY_STRUCTURE)
    public void limits(GameTestHelper test) { PreviewTests.limits(test); }

    @GameTest(template = EMPTY_STRUCTURE)
    public void interaction(GameTestHelper test) { PreviewTests.interaction(test); }
}
