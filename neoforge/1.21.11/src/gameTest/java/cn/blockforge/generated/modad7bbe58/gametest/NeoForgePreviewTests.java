package cn.blockforge.generated.modad7bbe58.gametest;

import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("okma_tests")
public final class NeoForgePreviewTests {
    public NeoForgePreviewTests(IEventBus bus) {
        var tests = DeferredRegister.create(Registries.TEST_FUNCTION, "okma_tests");
        tests.register("connected", () -> PreviewTests::connected);
        tests.register("diagonal", () -> PreviewTests::diagonal);
        tests.register("limits", () -> PreviewTests::limits);
        tests.register("interaction", () -> PreviewTests::interaction);
        tests.register(bus);
    }
}
