package cn.blockforge.generated.modad7bbe58;

import cn.blockforge.generated.modad7bbe58.client.ClientSetup;
import cn.blockforge.generated.modad7bbe58.server.ChainUndo;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "onekeyminer_addons";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public GeneratedMod(IEventBus modBus, ModContainer container) {
        if (FMLLoader.getCurrent().getDist() == Dist.CLIENT) {
            migrateLegacyClientConfig();
            container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
            ClientSetup.register(modBus, container);
        }
        modBus.addListener(UndoNetwork::register);
        modBus.addListener(ChainUndo::onCommonSetup);
    }

    private static void migrateLegacyClientConfig() {
        try {
            Path dir = FMLPaths.CONFIGDIR.get();
            Path legacy = dir.resolve("onekeyminer_chainable_visuals-client.toml");
            Path current = dir.resolve(MOD_ID + "-client.toml");
            if (Files.exists(legacy) && !Files.exists(current)) {
                Files.copy(legacy, current);
                LOGGER.info("已迁移旧版一键连锁附加配置至 {}。", current.getFileName());
            }
        } catch (Exception e) {
            LOGGER.warn("旧配置文件迁移失败，将由加载器读取现有配置或使用默认值。", e);
        }
    }
}
