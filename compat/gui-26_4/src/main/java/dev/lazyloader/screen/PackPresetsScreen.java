package dev.lazyloader.screen;

import dev.lazyloader.compat.ScreenCompat;
import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.mixin.PackSelectionModelAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PackPresetsScreen extends Screen {
    private final Screen parent;
    private final PackSelectionModel model;
    private final Runnable onApply;

    private EditBox nameBox;
    private PresetList presetList;

    public PackPresetsScreen(Screen parent, PackSelectionModel model, Runnable onApply) {
        super(Component.translatable("lazyloader.presets.title"));
        this.parent = parent;
        this.model = model;
        this.onApply = onApply;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int inputWidth = 180;
        int saveWidth = 96;
        int totalRowWidth = inputWidth + 6 + saveWidth;
        int startX = centerX - totalRowWidth / 2;

        this.nameBox = this.addRenderableWidget(
                new EditBox(this.font, startX, 34, inputWidth, 20, Component.translatable("lazyloader.presets.name_hint"))
        );
        this.nameBox.setHint(Component.translatable("lazyloader.presets.name_hint"));
        this.nameBox.setMaxLength(48);

        this.addRenderableWidget(
                Button.builder(Component.translatable("lazyloader.presets.save"), btn -> this.saveCurrentPreset())
                        .bounds(startX + inputWidth + 6, 34, saveWidth, 20)
                        .build()
        );

        int listTop = 62;
        int listHeight = Math.max(40, this.height - 102);
        this.presetList = this.addRenderableWidget(new PresetList(this.minecraft, this.width, listHeight, listTop, 28));
        this.rebuildList();

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, btn -> this.onClose())
                        .bounds(centerX - 100, this.height - 28, 200, 20)
                        .build()
        );
    }

    private void saveCurrentPreset() {
        String name = this.nameBox.getValue().trim();
        if (name.isEmpty()) {
            return;
        }
        List<String> selectedIds = this.model.getSelected()
                .map(PackSelectionModel.Entry::getId)
                .toList();
        LazyLoaderConfig.get().savePreset(name, selectedIds);
        this.nameBox.setValue("");
        this.rebuildList();
    }

    private void rebuildList() {
        if (this.presetList == null) {
            return;
        }
        this.presetList.clearEntriesPublic();
        Map<String, List<String>> presets = LazyLoaderConfig.get().packPresets;
        for (Map.Entry<String, List<String>> entry : presets.entrySet()) {
            this.presetList.addPresetEntry(entry.getKey(), entry.getValue());
        }
    }

    private void applyPreset(List<String> presetPackIds) {
        PackSelectionModelAccessor accessor = (PackSelectionModelAccessor) this.model;
        List<Pack> selected = accessor.lazyloader$getSelected();
        List<Pack> unselected = accessor.lazyloader$getUnselected();
        PackRepository repository = accessor.lazyloader$getRepository();

        Map<String, Pack> allAvailable = new HashMap<>();
        for (Pack pack : repository.getAvailablePacks()) {
            allAvailable.put(pack.getId(), pack);
        }

        List<Pack> newSelected = new ArrayList<>();
        // First add packs from the preset in their saved order
        for (String id : presetPackIds) {
            Pack pack = allAvailable.get(id);
            if (pack != null && !newSelected.contains(pack)) {
                newSelected.add(pack);
            }
        }
        // Keep any required packs that weren't in the preset
        for (Pack pack : repository.getAvailablePacks()) {
            if (pack.isRequired() && !newSelected.contains(pack)) {
                newSelected.add(pack);
            }
        }

        List<Pack> newUnselected = new ArrayList<>();
        for (Pack pack : repository.getAvailablePacks()) {
            if (!newSelected.contains(pack)) {
                newUnselected.add(pack);
            }
        }

        selected.clear();
        selected.addAll(newSelected);
        unselected.clear();
        unselected.addAll(newUnselected);

        accessor.lazyloader$updateRepoSelectedList();
        this.onApply.run();
        this.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 14, 0xFFFFFFFF);
        if (LazyLoaderConfig.get().packPresets.isEmpty()) {
            graphics.centeredText(
                    this.font,
                    Component.translatable("lazyloader.presets.empty"),
                    this.width / 2,
                    this.height / 2,
                    0xFFAAAAAA
            );
        }
    }

    @Override
    public void onClose() {
        ScreenCompat.setScreen(this.minecraft, this.parent);
    }

    private class PresetList extends ObjectSelectionList<PresetEntry> {
        public PresetList(Minecraft mc, int width, int height, int y, int itemHeight) {
            super(mc, width, height, y, itemHeight);
        }

        @Override
        public int getRowWidth() {
            return Math.min(320, this.width - 40);
        }

        public void clearEntriesPublic() {
            this.clearEntries();
        }

        public void addPresetEntry(String name, List<String> packIds) {
            this.addEntry(new PresetEntry(name, packIds));
        }
    }

    private class PresetEntry extends ObjectSelectionList.Entry<PresetEntry> {
        private final String name;
        private final List<String> packIds;

        private PresetEntry(String name, List<String> packIds) {
            this.name = name;
            this.packIds = packIds;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean isHovered) {
            int left = this.getContentX();
            int right = this.getContentRight();
            int midY = this.getContentYMiddle();

            String countText = " (" + this.packIds.size() + ")";
            graphics.text(PackPresetsScreen.this.font, this.name, left + 4, midY - 4, 0xFFFFFFFF, false);
            int nameWidth = PackPresetsScreen.this.font.width(this.name);
            graphics.text(PackPresetsScreen.this.font, countText, left + 4 + nameWidth, midY - 4, 0xFFAAAAAA, false);

            int delX = right - 20;
            int applyW = 54;
            int applyX = delX - applyW - 6;
            int btnY = midY - 9;
            int btnH = 18;

            int mouseX = graphics.mouseX();
            int mouseY = graphics.mouseY();
            boolean hoverApply = mouseX >= applyX && mouseX <= applyX + applyW && mouseY >= btnY && mouseY <= btnY + btnH;
            boolean hoverDel = mouseX >= delX && mouseX <= delX + 18 && mouseY >= btnY && mouseY <= btnY + btnH;

            graphics.fill(applyX, btnY, applyX + applyW, btnY + btnH, hoverApply ? 0xFF3A6B9F : 0xFF2B4B6F);
            graphics.outline(applyX, btnY, applyW, btnH, 0xFF66AADD);
            graphics.centeredText(
                    PackPresetsScreen.this.font,
                    Component.translatable("lazyloader.presets.apply"),
                    applyX + applyW / 2,
                    midY - 4,
                    0xFFFFFFFF
            );

            graphics.fill(delX, btnY, delX + 18, btnY + btnH, hoverDel ? 0xFF993333 : 0xFF552222);
            graphics.outline(delX, btnY, 18, btnH, 0xFFCC6666);
            graphics.centeredText(PackPresetsScreen.this.font, "✕", delX + 9, midY - 4, 0xFFFFFFFF);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (!event.isLeftMouse()) {
                return false;
            }
            int right = this.getContentRight();
            int midY = this.getContentYMiddle();
            int delX = right - 20;
            int applyW = 54;
            int applyX = delX - applyW - 6;
            int btnY = midY - 9;
            int btnH = 18;

            if (event.y() >= btnY && event.y() <= btnY + btnH) {
                if (event.x() >= applyX && event.x() <= applyX + applyW) {
                    PackPresetsScreen.this.applyPreset(this.packIds);
                    return true;
                }
                if (event.x() >= delX && event.x() <= delX + 18) {
                    LazyLoaderConfig.get().deletePreset(this.name);
                    PackPresetsScreen.this.rebuildList();
                    return true;
                }
            }
            if (doubleClick) {
                PackPresetsScreen.this.applyPreset(this.packIds);
                return true;
            }
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(this.name);
        }
    }
}
