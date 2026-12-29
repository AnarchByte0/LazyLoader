package dev.lazyloader.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.lazyloader.LazyLoaderCommon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LazyLoaderConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static Path configPath;
    private static LazyLoaderConfig instance = new LazyLoaderConfig();

    // Language features
    public boolean instantLanguageReload = true;
    public boolean pinnedLanguagesEnabled = true;
    public boolean quickLanguageToggleEnabled = true;
    public String quickLangPrimary = "uk_ua";
    public String quickLangSecondary = "en_us";
    public boolean showQuickToggleNotification = true;

    // Pack & server list features
    public boolean draggablePacksEnabled = true;
    public boolean draggableServersEnabled = true;
    public boolean smartPackReloadEnabled = true;
    public boolean skipIncompatiblePackWarning = true;
    public boolean packPresetsEnabled = true;

    // Stored data
    public List<String> pinnedLanguages = new ArrayList<>(List.of("uk_ua", "en_us"));
    public Map<String, List<String>> packPresets = new LinkedHashMap<>();

    public static void init(Path configDir) {
        configPath = configDir.resolve("lazyloader.json");
        load();
    }

    public static LazyLoaderConfig get() {
        return instance;
    }

    public static void load() {
        if (configPath == null) {
            return;
        }
        if (!Files.exists(configPath)) {
            instance = new LazyLoaderConfig();
            save();
            return;
        }
        try {
            String raw = Files.readString(configPath, StandardCharsets.UTF_8);
            LazyLoaderConfig loaded = GSON.fromJson(raw, LazyLoaderConfig.class);
            if (loaded != null) {
                loaded.sanitize();
                instance = loaded;
            } else {
                instance = new LazyLoaderConfig();
            }
        } catch (Exception e) {
            LazyLoaderCommon.LOGGER.warn("Failed to read lazyloader.json, using defaults: {}", e.getMessage());
            instance = new LazyLoaderConfig();
        }
    }

    public static void save() {
        if (configPath == null) {
            return;
        }
        try {
            Files.createDirectories(configPath.getParent());
            String json = GSON.toJson(instance);
            Path tmp = configPath.resolveSibling("lazyloader.json.tmp");
            Files.writeString(tmp, json, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, configPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LazyLoaderCommon.LOGGER.warn("Failed to save lazyloader.json: {}", e.getMessage());
        }
    }

    private void sanitize() {
        if (quickLangPrimary == null || quickLangPrimary.isBlank()) {
            quickLangPrimary = "uk_ua";
        }
        if (quickLangSecondary == null || quickLangSecondary.isBlank()) {
            quickLangSecondary = "en_us";
        }
        if (pinnedLanguages == null) {
            pinnedLanguages = new ArrayList<>();
        }
        if (packPresets == null) {
            packPresets = new LinkedHashMap<>();
        }
    }

    public boolean isPinned(String code) {
        return code != null && pinnedLanguages.contains(code);
    }

    public boolean togglePin(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        boolean pinned;
        if (pinnedLanguages.contains(code)) {
            pinnedLanguages.remove(code);
            pinned = false;
        } else {
            pinnedLanguages.add(code);
            pinned = true;
        }
        save();
        return pinned;
    }

    public void savePreset(String name, List<String> packIds) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        packPresets.put(trimmed, new ArrayList<>(packIds));
        save();
    }

    public void deletePreset(String name) {
        if (packPresets.remove(name) != null) {
            save();
        }
    }
}
