package dev.lazyloader.feature;

import dev.lazyloader.LazyLoaderCommon;
import dev.lazyloader.compat.ScreenCompat;
import dev.lazyloader.config.LazyLoaderConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.Component;

import java.util.Map;

public final class LanguageReloader {
    private LanguageReloader() {}

    public static long applyLanguageInstantly(Minecraft mc, String code) {
        long startNanos = System.nanoTime();
        LanguageManager manager = mc.getLanguageManager();
        manager.setSelected(code);
        mc.options.languageCode = code;
        mc.options.save();
        manager.onResourceManagerReload(mc.getResourceManager());
        mc.updateTitle();
        if (mc.player != null) {
            mc.options.broadcastOptions();
        }
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
        LazyLoaderCommon.LOGGER.debug("Instant language reload to '{}' completed in {} ms", code, elapsedMs);
        return elapsedMs;
    }

    public static void toggleQuickLanguage(Minecraft mc) {
        LazyLoaderConfig config = LazyLoaderConfig.get();
        if (!config.quickLanguageToggleEnabled) {
            return;
        }
        LanguageManager manager = mc.getLanguageManager();
        Map<String, LanguageInfo> available = manager.getLanguages();
        String current = manager.getSelected();
        String primary = config.quickLangPrimary;
        String secondary = config.quickLangSecondary;
        String target = current.equals(primary) ? secondary : primary;
        if (!available.containsKey(target)) {
            if (available.containsKey("en_us") && !current.equals("en_us")) {
                target = "en_us";
            } else {
                LazyLoaderCommon.LOGGER.warn("Quick language toggle target '{}' not found", target);
                return;
            }
        }

        long elapsedMs = applyLanguageInstantly(mc, target);
        LanguageInfo info = available.get(target);
        String displayName = info != null ? info.name() + " (" + info.region() + ")" : target;

        if (config.showQuickToggleNotification && mc.player != null) {
            mc.player.sendOverlayMessage(
                    Component.translatable("lazyloader.toast.lang_switched", displayName, elapsedMs)
            );
        }

        Screen currentScreen = ScreenCompat.getScreen(mc);
        if (currentScreen != null) {
            currentScreen.init(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
        }
    }
}
