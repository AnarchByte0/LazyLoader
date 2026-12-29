package dev.lazyloader;

import dev.lazyloader.compat.ScreenCompat;
import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.feature.LanguageReloader;
import dev.lazyloader.screen.LazyLoaderConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class LazyLoaderCommon {
    public static final String MOD_ID = "lazyloader";
    public static final Logger LOGGER = LoggerFactory.getLogger("LazyLoader");
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(MOD_ID, "general")
    );
    public static boolean suppressUnchangedPackReload = false;

    private LazyLoaderCommon() {}

    public static void init(Path configDir) {
        LazyLoaderConfig.init(configDir);
        LOGGER.info("LazyLoader initialized.");
    }

    public static void onClientTick(Minecraft mc, KeyMapping quickLangKey, KeyMapping openConfigKey) {
        if (quickLangKey != null) {
            while (quickLangKey.consumeClick()) {
                LanguageReloader.toggleQuickLanguage(mc);
            }
        }
        if (openConfigKey != null) {
            while (openConfigKey.consumeClick()) {
                if (ScreenCompat.getScreen(mc) == null) {
                    ScreenCompat.setScreen(mc, new LazyLoaderConfigScreen(null));
                }
            }
        }
    }
}
