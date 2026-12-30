package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ClientSetup {
    private static boolean startupNoticeShown;

    private ClientSetup() { }

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
        modBus.addListener(ClientSetup::setup);
        modBus.addListener(KeyBindings::register);
        modBus.addListener(HudOverlay::register);
        modBus.addListener(PreviewRenderTypes::register);
    }

    private static void setup(FMLClientSetupEvent event) {
        boolean bridge = ChainPositionBridge.previewApiAttached();
        if (!bridge && ModList.get().isLoaded("onekeyminer")) {
            GeneratedMod.LOGGER.warn("检测到 OneKeyMiner，但未能接入连锁预览接口，当前使用本地预判。");
        }
    }

    public static void notifyOnce(Minecraft mc) {
        if (startupNoticeShown || mc.player == null) return;
        startupNoticeShown = true;
        if (!ChainPositionBridge.previewApiAttached() && ModList.get().isLoaded("onekeyminer")) {
            mc.player.displayClientMessage(Component.translatable("msg.onekeyminer_addons.main_mod_outdated"), false);
        }
    }
}
