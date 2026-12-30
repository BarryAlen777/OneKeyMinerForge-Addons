package cn.blockforge.generated.modad7bbe58;

import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "onekeyminer_addons";
    public static final Logger LOGGER = LoggerFactory.getLogger("onekeyminer_addons");
    /** Client config handle, kept so the one-off default migration can persist changes. */
    public static volatile ModConfig CLIENT_CONFIG;

    public GeneratedMod(net.neoforged.bus.api.IEventBus modBus) {
        migrateLegacyClientConfig();
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        modBus.addListener(UndoNetwork::register);
    }

    // The modid changed from "onekeyminer_chainable_visuals" to "onekeyminer_addons" (r35),
    // which would otherwise silently reset everyone's highlight/undo settings. Copy the old
    // client config to the new name once; failures just fall back to defaults, never crash.
    private static void migrateLegacyClientConfig() {
        try {
            Path dir = FMLPaths.CONFIGDIR.get();
            Path legacy = dir.resolve("onekeyminer_chainable_visuals-client.toml");
            Path current = dir.resolve(MOD_ID + "-client.toml");
            if (Files.exists(legacy) && !Files.exists(current)) {
                Files.copy(legacy, current);
                LOGGER.info("[一键连锁附加] 已把旧版配置 onekeyminer_chainable_visuals-client.toml 迁移为 {}。", current.getFileName());
            }
        } catch (Exception e) {
            LOGGER.warn("[一键连锁附加] 旧配置文件迁移失败，本次使用默认设置。", e);
        }
    }
}
