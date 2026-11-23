package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.Config;
import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.List;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class ShapeScroll {
    private ShapeScroll() { }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        double delta = event.getScrollDelta();
        if (delta == 0 || !Double.isFinite(delta) || !KeyBindings.chainHeld(mc) || mc.player.isSpectator()
                || (Config.REQUIRE_SHIFT_FOR_SHAPE_SCROLL.get() && !Screen.hasShiftDown())) return;
        Access access = Bridge.ACCESS;
        if (access == null) return;
        Component selected = access.cycle(delta > 0 ? 1 : -1);
        if (selected != null) {
            event.setCanceled(true);
            mc.player.displayClientMessage(Component.translatable("msg.onekeyminer_addons.shape_selected", selected), true);
        }
    }

    private static final class Bridge {
        static final Access ACCESS = connect();

        private static Access connect() {
            if (!ModList.get().isLoaded("onekeyminer")) return null;
            try {
                Class<?> api = Class.forName("org.xiyu.onekeyminer.api.OneKeyMinerAPI");
                Class<?> shape = Class.forName("org.xiyu.onekeyminer.shape.ChainShape");
                return new Access(api.getMethod("getRegisteredShapes"), api.getMethod("getSelectedShape"),
                        api.getMethod("setSelectedShape", String.class), shape.getMethod("getId"),
                        shape.getMethod("getTranslationKey"));
            } catch (ReflectiveOperationException | LinkageError ignored) {
                return null;
            }
        }
    }

    private record Access(Method shapes, Method selected, Method select, Method id, Method translationKey) {
        Component cycle(int direction) {
            try {
                List<?> registered = (List<?>) shapes.invoke(null);
                if (registered.size() < 2) return null;
                Object current = selected.invoke(null);
                int index = -1;
                for (int i = 0; i < registered.size(); i++) {
                    if (id.invoke(registered.get(i)).toString().equals(current)) {
                        index = i;
                        break;
                    }
                }
                int next = index < 0 ? (direction > 0 ? 0 : registered.size() - 1)
                        : Math.floorMod(index + direction, registered.size());
                Object shape = registered.get(next);
                String name = (String) translationKey.invoke(shape);
                if (Boolean.TRUE.equals(select.invoke(null, id.invoke(shape).toString()))) {
                    return Component.translatable(name);
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
                // Keep normal hotbar scrolling if the optional integration is unavailable.
            }
            return null;
        }
    }
}
