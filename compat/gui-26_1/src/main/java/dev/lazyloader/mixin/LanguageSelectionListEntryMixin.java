package dev.lazyloader.mixin;

import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.feature.LanguageSearchHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.gui.screens.options.LanguageSelectScreen$LanguageSelectionList$Entry")
public abstract class LanguageSelectionListEntryMixin extends ObjectSelectionList.Entry<LanguageSelectionListEntryMixin> {
    private static final int STAR_HITBOX_WIDTH = 20;

    @Shadow
    @Final
    private String code;

    @Shadow(remap = false)
    @Final
    ObjectSelectionList<?> this$1;

    @Inject(method = "extractContent", at = @At("TAIL"))
    private void lazyloader$renderPinStar(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean isHovered, float partialTick, CallbackInfo ci) {
        LazyLoaderConfig config = LazyLoaderConfig.get();
        if (!config.pinnedLanguagesEnabled) {
            return;
        }
        boolean pinned = config.isPinned(this.code);
        if (!pinned && !isHovered) {
            return;
        }
        String star = pinned ? "\u2605" : "\u2606";
        int color = pinned ? 0xFFFFD700 : 0xFFAAAAAA;
        int x = this.getContentRight() - 12;
        int y = this.getContentYMiddle() - 4;
        graphics.text(Minecraft.getInstance().font, star, x, y, color, false);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void lazyloader$handlePinClick(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        LazyLoaderConfig config = LazyLoaderConfig.get();
        if (!config.pinnedLanguagesEnabled) {
            return;
        }
        boolean isRightClick = event.button() == 1;
        boolean isStarClick = event.button() == 0 && event.x() >= this.getContentRight() - STAR_HITBOX_WIDTH;
        if (isRightClick || isStarClick) {
            config.togglePin(this.code);
            if (this.this$1 instanceof LanguageSelectionListAccessor accessor) {
                String query = this.this$1 instanceof LanguageSearchHolder holder ? holder.lazyloader$getLastQuery() : "";
                accessor.lazyloader$filterEntries(query);
            }
            cir.setReturnValue(true);
        }
    }
}
