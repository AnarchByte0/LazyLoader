package dev.lazyloader.mixin;

import dev.lazyloader.config.LazyLoaderConfig;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TransferableSelectionList.PackEntry.class)
public abstract class TransferableSelectionListPackEntryMixin {
    @Shadow
    @Final
    private PackSelectionModel.Entry pack;

    @Accessor("pack")
    public abstract PackSelectionModel.Entry lazyloader$getPack();

    @Inject(method = "handlePackSelection", at = @At("HEAD"), cancellable = true)
    private void lazyloader$skipIncompatibleWarning(CallbackInfo ci) {
        if (LazyLoaderConfig.get().skipIncompatiblePackWarning) {
            this.pack.select();
            ci.cancel();
        }
    }
}
