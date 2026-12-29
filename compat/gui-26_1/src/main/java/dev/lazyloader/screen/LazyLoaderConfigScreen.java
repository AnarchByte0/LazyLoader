package dev.lazyloader.screen;

import dev.lazyloader.compat.ScreenCompat;
import dev.lazyloader.config.LazyLoaderConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class LazyLoaderConfigScreen extends Screen {
    private final Screen parent;
    private EditBox primaryLangBox;
    private EditBox secondaryLangBox;

    public LazyLoaderConfigScreen(Screen parent) {
        super(Component.translatable("lazyloader.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        LazyLoaderConfig cfg = LazyLoaderConfig.get();
        int colWidth = 152;
        int gap = 8;
        int leftX = this.width / 2 - colWidth - gap / 2;
        int rightX = this.width / 2 + gap / 2;
        int y = 38;
        int rowStep = 24;

        this.addToggle(leftX, y, colWidth, "lazyloader.config.instant_language_reload", cfg.instantLanguageReload, v -> cfg.instantLanguageReload = v);
        this.addToggle(rightX, y, colWidth, "lazyloader.config.pinned_languages", cfg.pinnedLanguagesEnabled, v -> cfg.pinnedLanguagesEnabled = v);
        y += rowStep;

        this.addToggle(leftX, y, colWidth, "lazyloader.config.quick_toggle", cfg.quickLanguageToggleEnabled, v -> cfg.quickLanguageToggleEnabled = v);
        this.addToggle(rightX, y, colWidth, "lazyloader.config.quick_toggle_toast", cfg.showQuickToggleNotification, v -> cfg.showQuickToggleNotification = v);
        y += rowStep;

        this.addToggle(leftX, y, colWidth, "lazyloader.config.draggable_packs", cfg.draggablePacksEnabled, v -> cfg.draggablePacksEnabled = v);
        this.addToggle(rightX, y, colWidth, "lazyloader.config.draggable_servers", cfg.draggableServersEnabled, v -> cfg.draggableServersEnabled = v);
        y += rowStep;

        this.addToggle(leftX, y, colWidth, "lazyloader.config.smart_pack_reload", cfg.smartPackReloadEnabled, v -> cfg.smartPackReloadEnabled = v);
        this.addToggle(rightX, y, colWidth, "lazyloader.config.skip_pack_warning", cfg.skipIncompatiblePackWarning, v -> cfg.skipIncompatiblePackWarning = v);
        y += rowStep;

        this.addToggle(leftX, y, colWidth * 2 + gap, "lazyloader.config.pack_presets", cfg.packPresetsEnabled, v -> cfg.packPresetsEnabled = v);
        y += rowStep + 14;

        this.primaryLangBox = this.addRenderableWidget(
                new EditBox(this.font, leftX, y, colWidth, 20, Component.translatable("lazyloader.config.primary_lang"))
        );
        this.primaryLangBox.setValue(cfg.quickLangPrimary);
        this.primaryLangBox.setMaxLength(16);

        this.secondaryLangBox = this.addRenderableWidget(
                new EditBox(this.font, rightX, y, colWidth, 20, Component.translatable("lazyloader.config.secondary_lang"))
        );
        this.secondaryLangBox.setValue(cfg.quickLangSecondary);
        this.secondaryLangBox.setMaxLength(16);

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, btn -> this.saveAndClose())
                        .bounds(this.width / 2 - 100, this.height - 28, 200, 20)
                        .build()
        );
    }

    private void addToggle(int x, int y, int width, String key, boolean initial, java.util.function.Consumer<Boolean> setter) {
        this.addRenderableWidget(
                CycleButton.onOffBuilder(initial)
                        .create(x, y, width, 20, Component.translatable(key), (btn, val) -> setter.accept(val))
        );
    }

    private void saveAndClose() {
        LazyLoaderConfig cfg = LazyLoaderConfig.get();
        if (this.primaryLangBox != null) {
            String p = this.primaryLangBox.getValue().trim().toLowerCase();
            if (!p.isEmpty()) {
                cfg.quickLangPrimary = p;
            }
        }
        if (this.secondaryLangBox != null) {
            String s = this.secondaryLangBox.getValue().trim().toLowerCase();
            if (!s.isEmpty()) {
                cfg.quickLangSecondary = s;
            }
        }
        LazyLoaderConfig.save();
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 14, 0xFFFFFFFF);

        int colWidth = 152;
        int gap = 8;
        int leftX = this.width / 2 - colWidth - gap / 2;
        int rightX = this.width / 2 + gap / 2;
        int labelY = 38 + 24 * 5 + 2;

        graphics.text(this.font, this.formatLangLabel("lazyloader.config.primary_lang", this.primaryLangBox), leftX, labelY, 0xFFDDDDDD, false);
        graphics.text(this.font, this.formatLangLabel("lazyloader.config.secondary_lang", this.secondaryLangBox), rightX, labelY, 0xFFDDDDDD, false);
    }

    private Component formatLangLabel(String key, EditBox box) {
        String code = box != null ? box.getValue().trim().toLowerCase() : "";
        LanguageInfo info = this.minecraft.getLanguageManager().getLanguage(code);
        String suffix = info != null ? " (" + info.name() + ")" : " (?)";
        return Component.translatable(key).copy().append(suffix);
    }

    @Override
    public void onClose() {
        ScreenCompat.setScreen(this.minecraft, this.parent);
    }
}
