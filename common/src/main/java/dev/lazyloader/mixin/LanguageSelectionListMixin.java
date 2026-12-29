package dev.lazyloader.mixin;

import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.feature.LanguageSearchHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;

@SuppressWarnings({"rawtypes", "unchecked"})
@Mixin(targets = "net.minecraft.client.gui.screens.options.LanguageSelectScreen$LanguageSelectionList")
public abstract class LanguageSelectionListMixin extends ObjectSelectionList implements LanguageSearchHolder {
    @Unique
    private String lazyloader$lastQuery = "";

    protected LanguageSelectionListMixin(Minecraft mc, int width, int height, int y, int itemHeight) {
        super(mc, width, height, y, itemHeight);
    }

    @Override
    public String lazyloader$getLastQuery() {
        return this.lazyloader$lastQuery;
    }

    @Inject(method = "filterEntries", at = @At("TAIL"))
    private void lazyloader$sortPinnedFirst(String query, CallbackInfo ci) {
        LanguageSearchHolder.setActiveList(this);
        this.lazyloader$lastQuery = query != null ? query : "";
        LazyLoaderConfig config = LazyLoaderConfig.get();
        if (!config.pinnedLanguagesEnabled || config.pinnedLanguages.isEmpty()) {
            return;
        }
        this.sort(Comparator.comparingInt((Object entry) -> {
            if (!(entry instanceof LanguageSelectionListEntryAccessor acc)) {
                return Integer.MAX_VALUE;
            }
            String code = acc.lazyloader$getCode();
            int idx = config.pinnedLanguages.indexOf(code);
            return idx >= 0 ? idx : Integer.MAX_VALUE;
        }));
    }
}
