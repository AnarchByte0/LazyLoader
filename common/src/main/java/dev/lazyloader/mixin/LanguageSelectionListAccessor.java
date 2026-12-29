package dev.lazyloader.mixin;

import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(targets = "net.minecraft.client.gui.screens.options.LanguageSelectScreen$LanguageSelectionList")
public interface LanguageSelectionListAccessor {
    @Invoker("filterEntries")
    void lazyloader$filterEntries(String query);
}
