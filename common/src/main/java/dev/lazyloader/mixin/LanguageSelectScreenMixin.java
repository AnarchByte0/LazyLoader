package dev.lazyloader.mixin;

import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.feature.LanguageReloader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.resources.language.LanguageManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.CompletableFuture;

@Mixin(LanguageSelectScreen.class)
public abstract class LanguageSelectScreenMixin {
    @Shadow
    @Final
    private LanguageManager languageManager;

    @Redirect(
            method = "onDone",
            require = 0,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;"
            )
    )
    private CompletableFuture<Void> lazyloader$instantReloadLanguage(Minecraft minecraft) {
        if (LazyLoaderConfig.get().instantLanguageReload) {
            LanguageReloader.applyLanguageInstantly(minecraft, this.languageManager.getSelected());
            return CompletableFuture.completedFuture(null);
        }
        return minecraft.reloadResourcePacks();
    }
}
