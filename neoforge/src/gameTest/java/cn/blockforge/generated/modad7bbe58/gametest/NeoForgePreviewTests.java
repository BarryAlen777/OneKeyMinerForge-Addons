package cn.blockforge.generated.modad7bbe58.gametest;

import java.io.File;
import javax.xml.parsers.ParserConfigurationException;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@Mod("okma_tests")
@GameTestHolder("okma_tests")
@PrefixGameTestTemplate(false)
public final class NeoForgePreviewTests {
    public NeoForgePreviewTests() throws ParserConfigurationException {
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("report.xml")));
    }

    @GameTest(template = "arena")
    public static void connected(GameTestHelper test) { PreviewTests.connected(test); }

    @GameTest(template = "arena")
    public static void diagonal(GameTestHelper test) { PreviewTests.diagonal(test); }

    @GameTest(template = "arena")
    public static void limits(GameTestHelper test) { PreviewTests.limits(test); }

    @GameTest(template = "arena")
    public static void interaction(GameTestHelper test) { PreviewTests.interaction(test); }
}
