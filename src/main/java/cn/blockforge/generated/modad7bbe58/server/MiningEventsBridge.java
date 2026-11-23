package cn.blockforge.generated.modad7bbe58.server;

import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;

/** Optional OneKeyMiner integration. No client classes are needed on a dedicated server. */
final class MiningEventsBridge {
    private static final String EVENTS = "org.xiyu.onekeyminer.api.event.";

    private MiningEventsBridge() { }

    static boolean install() {
        if (!ModList.get().isLoaded("onekeyminer")) return false;
        try {
            Class<?> bus = Class.forName(EVENTS + "ChainEvents");
            Class<?> pre = Class.forName(EVENTS + "PreActionEvent");
            Class<?> post = Class.forName(EVENTS + "PostActionEvent");
            Class<?> action = pre.getMethod("getActionType").getReturnType();
            Object mining = action.getField("MINING").get(null);
            EventAccess before = new EventAccess(pre);
            EventAccess after = new EventAccess(post);
            Method positions = post.getMethod("getSuccessPositions");
            Method registerPre = bus.getMethod("registerPreActionListener", action, Consumer.class);
            Method registerPost = bus.getMethod("registerPostActionListener", action, Consumer.class);
            Consumer<Object> preListener = event -> dispatch(before, null, event);
            Consumer<Object> postListener = event -> dispatch(after, positions, event);
            registerPre.invoke(null, mining, preListener);
            registerPost.invoke(null, mining, postListener);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            GeneratedMod.LOGGER.warn("无法接入 OneKeyMiner 的连锁挖掘事件，撤回功能未启用。", e);
            return false;
        }
    }

    private static void dispatch(EventAccess access, Method positions, Object event) {
        if (!ChainUndo.isAvailable()) return;
        try {
            if (access.player.invoke(event) instanceof ServerPlayer player
                    && access.level.invoke(event) instanceof ServerLevel level
                    && access.origin.invoke(event) instanceof BlockPos origin
                    && level.getServer().isSameThread()) {
                if (positions == null) {
                    ChainUndo.beforeMining(player, level, origin);
                } else if (positions.invoke(event) instanceof List<?> mined) {
                    ChainUndo.afterMining(player, level, origin, mined);
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            // Do not let an optional undo listener interrupt OneKeyMiner's own mining.
            ChainUndo.disable();
            GeneratedMod.LOGGER.warn("读取 OneKeyMiner 的连锁挖掘事件失败，已停用本次启动的撤回功能。", e);
        }
    }

    private record EventAccess(Method player, Method level, Method origin) {
        EventAccess(Class<?> event) throws NoSuchMethodException {
            this(event.getMethod("getPlayer"), event.getMethod("getLevel"), event.getMethod("getOriginPos"));
        }
    }
}
