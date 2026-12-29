package dev.lazyloader.mixin;

import dev.lazyloader.LazyLoaderCommon;
import net.minecraft.client.Options;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
    @Inject(method = "updateResourcePacks", at = @At("HEAD"), cancellable = true)
    private void lazyloader$skipUnchangedPackReload(PackRepository packRepository, CallbackInfo ci) {
        if (LazyLoaderCommon.suppressUnchangedPackReload) {
            LazyLoaderCommon.suppressUnchangedPackReload = false;
            ci.cancel();
        }
    }
}
