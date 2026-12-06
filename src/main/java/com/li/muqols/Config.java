package com.li.muqols;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 模组配置。
 * <p>
 * 注意时序：NeoForge 在物品注册之后才加载配置（{@code CommonModLoader#begin} 里先
 * {@code GameData#postRegisterEvents()}，再 {@code ConfigTracker#loadConfigs}），
 * 在注册阶段之前决定是否注册某个物品。
 * 这里在类加载时（模组构造器内）
 * 直接读取上一次保存的配置文件，用于本次启动的注册判断；配置界面中显示的值来自
 * {@link #SPEC}，修改后需要重启才生效。
 */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_MULTITOOL = BUILDER
            .comment("Enable multitool items.",
                    "Requires a restart of the game or server to take effect.",
                    "Warn: Client and server must use the same value, otherwise their item registries will differ.")
            .define("enableMultitool", true);

    public static final ModConfigSpec.BooleanValue ENABLE_FLIGHT_RING = BUILDER
            .comment("Enable flight rings (magic and electric).",
                    "Requires a restart of the game or server to take effect.",
                    "Warn: Client and server must use the same value, otherwise their item registries will differ.")
            .define("enableFlightRing", true);

    public static final ModConfigSpec.BooleanValue ENABLE_MAGIC_FLIGHT_RING = BUILDER
            .comment("Enable the magic flight ring's flight ability.",
                    "Requires a restart of the game or server to take effect.")
            .define("enableMagicFlightRing", true);

    public static final ModConfigSpec.BooleanValue ENABLE_ELECTRIC_FLIGHT_RING = BUILDER
            .comment("Enable the electric flight ring's flight ability.",
                    "Requires a restart of the game or server to take effect.")
            .define("enableElectricFlightRing", true);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static final boolean MULTITOOL_ENABLED = readBooleanFlag("enableMultitool");
    private static final boolean FLIGHT_RINGS_ENABLED = readBooleanFlag("enableFlightRing");

    private Config() {
    }

    public static boolean isMultitoolEnabled() {
        return MULTITOOL_ENABLED;
    }

    /**
     * 注册总开关：决定两个飞行指环是否注册。在注册阶段读取，使用启动早期读取的值。
     */
    public static boolean isFlightRingsEnabled() {
        return FLIGHT_RINGS_ENABLED;
    }

    /**
     * 功能开关：决定魔法指环能否授予飞行。
     */
    public static boolean isMagicFlightRingEnabled() {
        return ENABLE_MAGIC_FLIGHT_RING.get();
    }

    /**
     * 功能开关：决定电力指环能否授予飞行。
     */
    public static boolean isElectricFlightRingEnabled() {
        return ENABLE_ELECTRIC_FLIGHT_RING.get();
    }

    /**
     * 在配置系统加载之前读取配置文件中的开关。文件不存在（首次启动）或读取失败时按默认值开启处理。
     */
    private static boolean readBooleanFlag(String key) {
        Path path = FMLPaths.CONFIGDIR.get().resolve(MoreUsefulQualityofLifeStuff.MOD_ID + "-common.toml");
        if (!Files.isRegularFile(path)) {
            return true;
        }

        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String trimmed = line.strip();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("[")) {
                    continue;
                }
                int separator = trimmed.indexOf('=');
                if (separator < 0) {
                    continue;
                }
                if (key.equals(trimmed.substring(0, separator).strip())) {
                    return !"false".equalsIgnoreCase(stripComment(trimmed.substring(separator + 1)));
                }
            }
        } catch (IOException e) {
            MoreUsefulQualityofLifeStuff.LOGGER.warn("Could not read the '{}' setting early from {}", key, path, e);
        }
        return true;
    }

    /**
     * 去掉值后面可能存在的行内注释（例如手工编辑出来的 {@code enableFlightRing = false # 关闭}）。
     */
    private static String stripComment(String value) {
        int comment = value.indexOf('#');
        return (comment < 0 ? value : value.substring(0, comment)).strip();
    }
}
