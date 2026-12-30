package cn.blockforge.generated.modad7bbe58;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.function.Function;

public final class Config {
    public static final Config SPEC = new Config();
    private final Properties values = new Properties();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve(GeneratedMod.MOD_ID + ".properties");

    private Config() {
        if (!Files.exists(file)) return;
        try (var reader = Files.newBufferedReader(file)) {
            values.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            GeneratedMod.LOGGER.warn("Cannot read client settings", e);
        }
    }

    public void save() {
        try (var writer = Files.newBufferedWriter(file)) {
            values.store(writer, GeneratedMod.MOD_ID);
        } catch (IOException e) {
            GeneratedMod.LOGGER.warn("Cannot save client settings", e);
        }
    }

    public static final class Option<T extends Comparable<T>> {
        private final String key;
        private T value;

        private Option(String key, T fallback, T min, T max, Function<String, T> parse) {
            this.key = key;
            value = fallback;
            String raw = SPEC.values.getProperty(key);
            if (raw == null) return;
            try {
                T parsed = parse.apply(raw);
                if (parsed.compareTo(min) >= 0 && parsed.compareTo(max) <= 0) value = parsed;
            } catch (IllegalArgumentException e) {
                GeneratedMod.LOGGER.warn("Invalid setting {}", key);
            }
        }

        public T get() { return value; }

        public void set(T value) {
            this.value = value;
            SPEC.values.setProperty(key, value.toString());
        }
    }

    private static Option<Boolean> flag(String key, boolean fallback) {
        return new Option<>(key, fallback, false, true, raw -> {
            if (!"true".equalsIgnoreCase(raw) && !"false".equalsIgnoreCase(raw))
                throw new IllegalArgumentException(raw);
            return Boolean.valueOf(raw);
        });
    }

    public static final int DEFAULT_COLOR_MINING = 0xFFFFFFFF;
    public static final int DEFAULT_COLOR_INTERACTION = 0xD8D8F4FF;
    public static final int DEFAULT_COLOR_SHEEP = 0xF0F0F0FF;
    public static final Option<Boolean> SHOW_MINING = flag("showMining", true);
    public static final Option<Boolean> FOLLOW_MAIN_MOD = flag("followMainMod", true);
    public static final Option<Boolean> SHOW_INTERACTION = flag("showInteraction", true);
    public static final Option<Boolean> MERGED_OUTLINE = flag("mergedOutline", true);
    public static final Option<Boolean> OUTLINE_MODE = flag("outlineMode", false);
    public static final Option<Boolean> SHOW_THROUGH_WALLS = flag("showThroughWalls", false);
    public static final Option<Double> LINE_ALPHA = new Option<>("lineAlpha", 1.0D, 0.0D, 1.0D, Double::valueOf);
    public static final Option<Integer> MAX_CHAIN_BLOCKS = new Option<>("maxChainBlocks", 64, 2, 4096, Integer::valueOf);
    public static final Option<Integer> MAX_CHAIN_DEPTH = new Option<>("maxChainDepth", 16, 1, 64, Integer::valueOf);
    public static final Option<Boolean> DIAGONAL_CHAINING = flag("diagonalChaining", false);
    public static final Option<Boolean> SHOW_PARTICLES = flag("showParticles", false);
    public static final Option<Double> PARTICLE_ALPHA = new Option<>("particleDensity", 0.65D, 0.1D, 1.0D, Double::valueOf);
    public static final Option<Boolean> SHOW_HUD = flag("showHud", true);
    public static final Option<Boolean> PLAY_CHAIN_SOUNDS = flag("playChainSounds", false);
    public static final Option<Double> SOUND_VOLUME = new Option<>("soundVolume", 0.55D, 0.0D, 1.0D, Double::valueOf);
    public static final Option<Boolean> SHOW_SHEEP = flag("showSheep", true);
    public static final Option<Integer> SHEEP_RANGE = new Option<>("sheepRange", 24, 4, 64, Integer::valueOf);
    public static final Option<Integer> COLOR_MINING = new Option<>("colorMining", DEFAULT_COLOR_MINING, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer::valueOf);
    public static final Option<Integer> COLOR_INTERACTION = new Option<>("colorInteraction", DEFAULT_COLOR_INTERACTION, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer::valueOf);
    public static final Option<Integer> COLOR_SHEEP = new Option<>("colorSheep", DEFAULT_COLOR_SHEEP, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer::valueOf);
    public static final Option<Boolean> REQUIRE_SHIFT_FOR_SHAPE_SCROLL = flag("requireShiftForShapeScroll", false);
    public static final Option<Boolean> CUSTOM_RENDER_PIPELINE = flag("customRenderPipeline", true);
    public static final Option<Integer> REFRESH_TICKS = new Option<>("refreshTicks", 4, 1, 20, Integer::valueOf);
}
