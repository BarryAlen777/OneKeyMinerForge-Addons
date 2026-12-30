package cn.blockforge.generated.modad7bbe58.gametest.mixin;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraftforge.server.loading.ServerModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Forge 55/56 forward GameTest arguments to the dedicated server parser.
@Mixin(value = net.minecraftforge.gametest.GameTestMain.class, remap = false)
abstract class ForgeTestLauncher {
    @Inject(method = "main", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/Main;main([Ljava/lang/String;)V"), cancellable = true, require = 1)
    private static void launch(String[] args, CallbackInfo callback) throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        ServerModLoader.load();
        net.minecraft.gametest.Main.main(args);
        callback.cancel();
    }
}
