package cn.blockforge.generated.modad7bbe58.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;

@Mod("okma_tests")
public final class ForgePreviewTests {
    public ForgePreviewTests(FMLJavaModLoadingContext context) {
        var tests = DeferredRegister.create(Registries.TEST_FUNCTION, "okma_tests");
        tests.register("connected", () -> PreviewTests::connected);
        tests.register("diagonal", () -> PreviewTests::diagonal);
        tests.register("limits", () -> PreviewTests::limits);
        tests.register("interaction", () -> PreviewTests::interaction);
        tests.register(context.getModBusGroup());
    }
}
