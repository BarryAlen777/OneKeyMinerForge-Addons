package cn.blockforge.generated.modad7bbe58.client;

import cn.blockforge.generated.modad7bbe58.Config;
import cn.blockforge.generated.modad7bbe58.GeneratedMod;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class ForgeVisualEvents {
    private static boolean defaultsMigrated;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void sampleBeforeMainMod(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) ChainScanner.beforeMainTick(Minecraft.getInstance());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        migrateDefaultsOnce();
        ClientVisualEvents.clientTick();
    }

    @SubscribeEvent
    public static void renderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)
            ClientVisualEvents.renderLevel(event.getPoseStack(), event.getCamera());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void replaceVanillaAimBox(RenderHighlightEvent.Block event) {
        if (ClientVisualEvents.replaceVanillaAimBox(event.getCamera(), event.getTarget().getBlockPos()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void renderHud(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay().id().equals(VanillaGuiOverlay.CROSSHAIR.type().id()))
            HudOverlay.render(event.getGuiGraphics());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        if (ShapeScroll.onScroll(event.getScrollDelta())) event.setCanceled(true);
    }

    /**
     * r7 switched the out-of-the-box look to FTB Ultimine's style (opaque white outline, no
     * halo) and turned particles/sounds off by default. Players upgrading from r6 still have
     * the old values written into their TOML, so the new defaults alone would never reach
     * them. Once per session, if the config predates the switch, push the new values in and
     * bump the marker; users who never touched these options end up exactly at the defaults.
     *
     * <p>Two outcomes are distinguished deliberately (audit report issue 18). "Config not
     * loaded yet" is transient - the client config handle can lag the first tick by a frame -
     * so it must NOT latch the flag or those players keep their stale r6 defaults forever.
     * "Migration attempted but failed" (e.g. a read-only TOML) does latch, so we never re-run
     * and re-stomp a value the player is actively changing.</p>
     */
    private static void migrateDefaultsOnce() {
        if (defaultsMigrated) return;
        // Transient: the config has not finished loading this session. Retry next tick; do
        // not set the flag, or the migration would be skipped for the whole game forever.
        if (GeneratedMod.CLIENT_CONFIG == null) return;
        try {
            if (Config.DEFAULTS_REVISION.get() >= 2) {
                defaultsMigrated = true; // already migrated in a past launch; nothing to do
                return;
            }
            Config.SHOW_PARTICLES.set(false);
            Config.PLAY_CHAIN_SOUNDS.set(false);
            Config.OUTLINE_MODE.set(false);
            Config.LINE_ALPHA.set(1.0D);
            Config.COLOR_MINING.set(0xFFFFFFFF);
            Config.DEFAULTS_REVISION.set(2);
            GeneratedMod.CLIENT_CONFIG.save();
            defaultsMigrated = true;
            GeneratedMod.LOGGER.info("[一键连锁附加] 已把升级玩家旧的显示默认值迁移为 FTB 风格（白色实轮廓、默认关闭粒子与音效）。"
                    + "想改回去随时按 N 进设置调整。");
        } catch (Throwable t) {
            // A real attempt failed (config present but read/save errored). Latch so we do not
            // loop every tick; the in-session FTB-style display still holds.
            defaultsMigrated = true;
            GeneratedMod.LOGGER.warn("[一键连锁附加] 默认值迁移未完成（可能配置文件只读），"
                    + "本局游戏内已按 FTB 风格显示，不影响连锁功能本身。", t);
        }
    }
}
