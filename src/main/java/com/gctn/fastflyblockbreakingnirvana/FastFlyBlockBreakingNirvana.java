package com.gctn.fastflyblockbreakingnirvana;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(FastFlyBlockBreakingNirvana.MOD_ID)
public final class FastFlyBlockBreakingNirvana {
    public static final String MOD_ID = "fastflyblockbreakingnirvana";
    public static final boolean ALWAYS_FAST_BREAKING = loadConfig();

    private static boolean loadConfig() {
        // 沿用原模组的文件名和键。只在首次启动时写入默认值，保留已有注释和其他配置。
        Path path = FMLPaths.CONFIGDIR.get().resolve("fastflyblockbreaking.properties");
        try {
            if (Files.notExists(path)) {
                Files.writeString(path, "alwaysFastBreaking=false\n", StandardOpenOption.CREATE_NEW);
                return false;
            }

            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(path)) {
                properties.load(input);
            }
            return Boolean.parseBoolean(properties.getProperty("alwaysFastBreaking"));
        } catch (IOException | IllegalArgumentException exception) {
            LogUtils.getLogger().error("Cannot load {}. Using alwaysFastBreaking=false.", path, exception);
            return false;
        }
    }
}
