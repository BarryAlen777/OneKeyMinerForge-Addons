package cn.blockforge.generated.modad7bbe58.gametest.mixin;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraftforge.server.loading.ServerModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import cn.blockforge.generated.modad7bbe58.gametest.PreviewTests;

// Forge 39 has no GameTest launch target. Bootstrap the vanilla GameTest server in the test run only.
@Mixin(value = net.minecraft.server.Main.class, remap = false)
abstract class TestServerLauncher {
    @Inject(method = "main", at = @At("HEAD"), cancellable = true, require = 1)
    private static void startTests(String[] args, CallbackInfo ci) throws Exception {
        // MinecraftServer.tickChildren only advances GameTestTicker in IDE mode on 1.18.1.
        SharedConstants.IS_RUNNING_IN_IDE = true;
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ServerModLoader.load();
        GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File("report.xml")));
        var tests = List.of(
                new TestFunction("preview", "connected", "arena", 20, 0, true, PreviewTests::connected),
                new TestFunction("preview", "diagonal", "arena", 20, 0, true, PreviewTests::diagonal),
                new TestFunction("preview", "limits", "arena", 20, 0, true, PreviewTests::limits),
                new TestFunction("preview", "interaction", "arena", 20, 0, true, PreviewTests::interaction));
        var batches = GameTestRunner.groupTestsIntoBatches(tests);
        var storage = LevelStorageSource.createDefault(Path.of(".")).createAccess("tests");
        var registries = RegistryAccess.builtin();
        var packs = new PackRepository(PackType.SERVER_DATA, new ServerPacksSource());
        MinecraftServer.configurePackRepository(packs, net.minecraft.world.level.DataPackConfig.DEFAULT, false);
        var resources = ServerResources.loadResources(packs.openAllSelected(), registries,
                Commands.CommandSelection.DEDICATED, 2, Util.backgroundExecutor(), Runnable::run).get();
        resources.updateGlobals();
        MinecraftServer.spin(thread -> new GameTestServer(thread, storage, packs, resources, batches,
                new BlockPos(0, 4, 0), registries));
        ci.cancel();
    }
}
