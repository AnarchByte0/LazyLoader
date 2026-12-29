package dev.lazyloader.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.gui.screens.options.LanguageSelectScreen$LanguageSelectionList$Entry")
public interface LanguageSelectionListEntryAccessor {
    @Accessor("code")
    String lazyloader$getCode();
}
