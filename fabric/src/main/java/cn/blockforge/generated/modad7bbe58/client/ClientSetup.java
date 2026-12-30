package cn.blockforge.generated.modad7bbe58.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ClientSetup {
    private static boolean startupNoticeShown;

    private ClientSetup() { }

    public static void notifyOnce(Minecraft mc) {
        if (startupNoticeShown || mc.player == null) return;
        startupNoticeShown = true;
        if (!ChainPositionBridge.previewApiAttached() && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("onekeyminer")) {
            mc.player.displayClientMessage(
                    new net.minecraft.network.chat.TranslatableComponent("msg.onekeyminer_addons.main_mod_outdated"), false);
        }
    }

}
