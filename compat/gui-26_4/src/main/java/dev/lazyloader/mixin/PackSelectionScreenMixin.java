package dev.lazyloader.mixin;

import dev.lazyloader.LazyLoaderCommon;
import dev.lazyloader.compat.ScreenCompat;
import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.feature.DragRenderHelper;
import dev.lazyloader.screen.PackPresetsScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Mixin(PackSelectionScreen.class)
public abstract class PackSelectionScreenMixin extends Screen {
    @Shadow
    @Final
    private PackSelectionModel model;

    @Shadow
    @Final
    private Path packDir;

    @Shadow
    private TransferableSelectionList availablePackList;

    @Shadow
    private TransferableSelectionList selectedPackList;

    @Shadow
    protected abstract void populateLists(PackSelectionModel.EntryBase entry);

    @Unique
    private List<String> lazyloader$initialSelectedIds;

    @Unique
    private Button lazyloader$presetsButton;

    // Drag & drop state
    @Unique
    private PackSelectionModel.Entry lazyloader$draggingPack;
    @Unique
    private boolean lazyloader$dragFromSelected;
    @Unique
    private double lazyloader$dragStartX;
    @Unique
    private double lazyloader$dragStartY;
    @Unique
    private boolean lazyloader$dragActive;
    @Unique
    private TransferableSelectionList lazyloader$hoveredList;
    @Unique
    private int lazyloader$dropIndex = -1;

    protected PackSelectionScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void lazyloader$onInit(CallbackInfo ci) {
        this.lazyloader$resetDrag();
        if (this.lazyloader$initialSelectedIds == null) {
            this.lazyloader$initialSelectedIds = this.model.getSelected()
                    .map(PackSelectionModel.Entry::getId)
                    .toList();
        }
        LazyLoaderConfig config = LazyLoaderConfig.get();
        if (config.packPresetsEnabled && this.packDir.equals(this.minecraft.getResourcePackDirectory())) {
            this.lazyloader$presetsButton = this.addRenderableWidget(
                    Button.builder(
                                    Component.translatable("lazyloader.packs.presets"),
                                    btn -> ScreenCompat.setScreen(
                                            this.minecraft,
                                            new PackPresetsScreen(this, this.model, () -> this.populateLists(null))
                                    )
                            )
                            .bounds(8, 8, 74, 20)
                            .build()
            );
        }
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void lazyloader$onReposition(CallbackInfo ci) {
        if (this.lazyloader$presetsButton != null) {
            this.lazyloader$presetsButton.setPosition(8, 8);
        }
    }

    @Unique
    private void lazyloader$resetDrag() {
        this.lazyloader$draggingPack = null;
        this.lazyloader$dragActive = false;
        this.lazyloader$hoveredList = null;
        this.lazyloader$dropIndex = -1;
    }

    @Inject(method = "onClose", at = @At("HEAD"))
    private void lazyloader$beforeClose(CallbackInfo ci) {
        this.lazyloader$resetDrag();
        if (LazyLoaderConfig.get().smartPackReloadEnabled
                && this.lazyloader$initialSelectedIds != null
                && this.minecraft != null
                && this.packDir.equals(this.minecraft.getResourcePackDirectory())) {
            List<String> currentSelectedIds = this.model.getSelected()
                    .map(PackSelectionModel.Entry::getId)
                    .toList();
            if (currentSelectedIds.equals(this.lazyloader$initialSelectedIds)) {
                LazyLoaderCommon.suppressUnchangedPackReload = true;
            }
        }
    }

    @Inject(method = "onClose", at = @At("RETURN"))
    private void lazyloader$afterClose(CallbackInfo ci) {
        LazyLoaderCommon.suppressUnchangedPackReload = false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (LazyLoaderConfig.get().draggablePacksEnabled && event.isLeftMouse() && !doubleClick) {
            if (this.lazyloader$tryStartDrag(this.selectedPackList, event, true)
                    || this.lazyloader$tryStartDrag(this.availablePackList, event, false)) {
                // Keep passing click through so buttons/arrows still work; drag only activates after >5px move
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Unique
    private boolean lazyloader$tryStartDrag(TransferableSelectionList list, MouseButtonEvent event, boolean fromSelected) {
        if (list == null || !list.isMouseOver(event.x(), event.y())) {
            return false;
        }
        Optional<net.minecraft.client.gui.components.events.GuiEventListener> childOpt = list.getChildAt(event.x(), event.y());
        if (childOpt.isPresent() && childOpt.get() instanceof TransferableSelectionList.PackEntry packEntry) {
            // Do not hijack clicks on the left 32px icon/arrow zone
            if (event.x() < packEntry.getContentX() + 34) {
                return false;
            }
            PackSelectionModel.Entry entry = ((TransferableSelectionListPackEntryAccessor) packEntry).lazyloader$getPack();
            if (fromSelected && !entry.canUnselect() && entry.isFixedPosition()) {
                return false;
            }
            this.lazyloader$draggingPack = entry;
            this.lazyloader$dragFromSelected = fromSelected;
            this.lazyloader$dragStartX = event.x();
            this.lazyloader$dragStartY = event.y();
            this.lazyloader$dragActive = false;
            this.lazyloader$hoveredList = list;
            this.lazyloader$dropIndex = -1;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.lazyloader$draggingPack != null && event.isLeftMouse()) {
            double dx = event.x() - this.lazyloader$dragStartX;
            double dy = event.y() - this.lazyloader$dragStartY;
            if (!this.lazyloader$dragActive && (dx * dx + dy * dy) > 25.0) {
                this.lazyloader$dragActive = true;
            }
            if (this.lazyloader$dragActive) {
                if (this.selectedPackList != null && this.selectedPackList.isMouseOver(event.x(), event.y())) {
                    this.lazyloader$hoveredList = this.selectedPackList;
                    DragRenderHelper.autoScroll(this.selectedPackList, event.y());
                    int startIdx = this.lazyloader$firstPackChildIndex(this.selectedPackList);
                    this.lazyloader$dropIndex = DragRenderHelper.computeInsertIndex(
                            this.selectedPackList, event.y(), startIdx, this.selectedPackList.children().size()
                    );
                } else if (this.availablePackList != null && this.availablePackList.isMouseOver(event.x(), event.y())) {
                    this.lazyloader$hoveredList = this.availablePackList;
                    DragRenderHelper.autoScroll(this.availablePackList, event.y());
                    int startIdx = this.lazyloader$firstPackChildIndex(this.availablePackList);
                    this.lazyloader$dropIndex = DragRenderHelper.computeInsertIndex(
                            this.availablePackList, event.y(), startIdx, this.availablePackList.children().size()
                    );
                } else {
                    this.lazyloader$hoveredList = null;
                    this.lazyloader$dropIndex = -1;
                }
                return true;
            }
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.lazyloader$draggingPack != null) {
            boolean wasActive = this.lazyloader$dragActive;
            PackSelectionModel.Entry dragged = this.lazyloader$draggingPack;
            boolean fromSelected = this.lazyloader$dragFromSelected;
            TransferableSelectionList targetList = this.lazyloader$hoveredList;
            int dropIdx = this.lazyloader$dropIndex;

            this.lazyloader$draggingPack = null;
            this.lazyloader$dragActive = false;
            this.lazyloader$hoveredList = null;
            this.lazyloader$dropIndex = -1;

            if (wasActive && targetList != null) {
                this.lazyloader$applyDrop(dragged, fromSelected, targetList == this.selectedPackList, dropIdx);
                return true;
            }
        }
        return super.mouseReleased(event);
    }

    @Unique
    private void lazyloader$applyDrop(PackSelectionModel.Entry dragged, boolean fromSelected, boolean toSelected, int dropIdx) {
        PackSelectionModelAccessor accessor = (PackSelectionModelAccessor) this.model;
        List<Pack> selected = accessor.lazyloader$getSelected();
        List<Pack> unselected = accessor.lazyloader$getUnselected();
        String id = dragged.getId();

        if (fromSelected && toSelected) {
            int currentIdx = this.lazyloader$indexOfPack(selected, id);
            if (currentIdx < 0) {
                return;
            }
            Pack pack = selected.get(currentIdx);
            if (pack.isFixedPosition()) {
                return;
            }
            int targetIdx = this.lazyloader$resolveSelectedInsertIndex(selected, dropIdx);
            if (targetIdx > currentIdx) {
                targetIdx--;
            }
            if (targetIdx == currentIdx) {
                return;
            }
            selected.remove(currentIdx);
            int clamped = this.lazyloader$clampForFixedPacks(selected, targetIdx);
            selected.add(clamped, pack);
            accessor.lazyloader$updateRepoSelectedList();
            accessor.lazyloader$getOnListChanged().accept(null);
        } else if (!fromSelected && toSelected) {
            int srcIdx = this.lazyloader$indexOfPack(unselected, id);
            if (srcIdx < 0) {
                return;
            }
            Pack pack = unselected.remove(srcIdx);
            int targetIdx = this.lazyloader$resolveSelectedInsertIndex(selected, dropIdx);
            int clamped = this.lazyloader$clampForFixedPacks(selected, targetIdx);
            selected.add(clamped, pack);
            accessor.lazyloader$updateRepoSelectedList();
            accessor.lazyloader$getOnListChanged().accept(null);
        } else if (fromSelected) {
            if (!dragged.canUnselect()) {
                return;
            }
            dragged.unselect();
        }
    }

    @Unique
    private int lazyloader$firstPackChildIndex(TransferableSelectionList list) {
        if (list == null) {
            return 0;
        }
        List<?> children = list.children();
        for (int i = 0; i < children.size(); i++) {
            if (children.get(i) instanceof TransferableSelectionList.PackEntry) {
                return i;
            }
        }
        return children.size();
    }

    @Unique
    private int lazyloader$resolveSelectedInsertIndex(List<Pack> selected, int dropChildIdx) {
        if (this.selectedPackList != null) {
            List<?> children = this.selectedPackList.children();
            if (dropChildIdx >= 0 && dropChildIdx < children.size()
                    && children.get(dropChildIdx) instanceof TransferableSelectionList.PackEntry targetEntry) {
                String targetId = ((TransferableSelectionListPackEntryAccessor) targetEntry).lazyloader$getPack().getId();
                int idx = this.lazyloader$indexOfPack(selected, targetId);
                if (idx >= 0) {
                    return idx;
                }
            }
        }
        return selected.size();
    }

    @Unique
    private int lazyloader$indexOfPack(List<Pack> packs, String id) {
        for (int i = 0; i < packs.size(); i++) {
            if (packs.get(i).getId().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    @Unique
    private int lazyloader$clampForFixedPacks(List<Pack> selected, int desiredIndex) {
        int min = 0;
        while (min < selected.size() && selected.get(min).isFixedPosition() && selected.get(min).getDefaultPosition() == Pack.Position.TOP) {
            min++;
        }
        int max = selected.size();
        while (max > min && selected.get(max - 1).isFixedPosition() && selected.get(max - 1).getDefaultPosition() == Pack.Position.BOTTOM) {
            max--;
        }
        return Math.max(min, Math.min(desiredIndex, max));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.lazyloader$dragActive && this.lazyloader$draggingPack != null) {
            if (this.lazyloader$hoveredList != null && this.lazyloader$dropIndex >= 0) {
                int startIdx = this.lazyloader$firstPackChildIndex(this.lazyloader$hoveredList);
                int y = DragRenderHelper.computeDropLineY(
                        this.lazyloader$hoveredList,
                        this.lazyloader$dropIndex,
                        startIdx,
                        this.lazyloader$hoveredList.children().size()
                );
                DragRenderHelper.renderDropLine(
                        graphics,
                        this.lazyloader$hoveredList.getRowLeft(),
                        this.lazyloader$hoveredList.getRowRight(),
                        y
                );
            }
            DragRenderHelper.renderGhost(
                    graphics,
                    this.font,
                    this.lazyloader$draggingPack.getTitle(),
                    graphics.mouseX(),
                    graphics.mouseY()
            );
        }
    }
}
