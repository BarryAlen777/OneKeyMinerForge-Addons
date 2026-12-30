package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import cn.blockforge.generated.modad7bbe58.UndoNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class UndoHotkey {
    private UndoHotkey() { }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() == InputConstants.PRESS) {
            handlePress(InputConstants.getKey(event.getKeyEvent()));
        }
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Post event) {
        if (event.getAction() == InputConstants.PRESS) {
            handlePress(InputConstants.Type.MOUSE.getOrCreate(event.getButton()));
        }
    }

    private static void handlePress(InputConstants.Key key) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.screen() != null || mc.isPaused()
                || !mc.mouseHandler.isMouseGrabbed() || KeyBindings.UNDO_KEY.isUnbound()
                || !KeyBindings.UNDO_KEY.isActiveAndMatches(key)) return;

        ClientPacketListener connection = mc.getConnection();
        if (connection == null) return;
        if (UndoNetwork.isSupported(connection)) {
            ClientPacketDistributor.sendToServer(UndoNetwork.request());
        } else {
            mc.player.sendOverlayMessage(Component.translatable("msg.onekeyminer_addons.undo.unsupported"));
        }
    }
}
