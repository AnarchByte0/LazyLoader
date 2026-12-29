package dev.lazyloader.mixin;

import dev.lazyloader.config.LazyLoaderConfig;
import dev.lazyloader.feature.DragRenderHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;
import java.util.Optional;

@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin extends Screen {
    @Shadow
    protected ServerSelectionList serverSelectionList;

    @Shadow
    public abstract ServerList getServers();

    @Unique
    private ServerSelectionList.OnlineServerEntry lazyloader$draggingServer;
    @Unique
    private int lazyloader$dragStartIndex = -1;
    @Unique
    private double lazyloader$dragStartX;
    @Unique
    private double lazyloader$dragStartY;
    @Unique
    private boolean lazyloader$dragActive;
    @Unique
    private int lazyloader$dropIndex = -1;

    protected JoinMultiplayerScreenMixin(Component title) {
        super(title);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (LazyLoaderConfig.get().draggableServersEnabled && event.isLeftMouse() && !doubleClick && this.serverSelectionList != null) {
            if (this.serverSelectionList.isMouseOver(event.x(), event.y())) {
                Optional<GuiEventListener> childOpt = this.serverSelectionList.getChildAt(event.x(), event.y());
                if (childOpt.isPresent() && childOpt.get() instanceof ServerSelectionList.OnlineServerEntry entry) {
                    // Preserve left 32px join/move arrow buttons
                    if (event.x() >= entry.getContentX() + 34) {
                        List<ServerSelectionList.OnlineServerEntry> online =
                                ((ServerSelectionListAccessor) this.serverSelectionList).lazyloader$getOnlineServers();
                        int idx = online.indexOf(entry);
                        if (idx >= 0) {
                            this.lazyloader$draggingServer = entry;
                            this.lazyloader$dragStartIndex = idx;
                            this.lazyloader$dragStartX = event.x();
                            this.lazyloader$dragStartY = event.y();
                            this.lazyloader$dragActive = false;
                            this.lazyloader$dropIndex = idx;
                        }
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.lazyloader$draggingServer != null && event.isLeftMouse() && this.serverSelectionList != null) {
            double dx = event.x() - this.lazyloader$dragStartX;
            double dy = event.y() - this.lazyloader$dragStartY;
            if (!this.lazyloader$dragActive && (dx * dx + dy * dy) > 25.0) {
                this.lazyloader$dragActive = true;
            }
            if (this.lazyloader$dragActive) {
                DragRenderHelper.autoScroll(this.serverSelectionList, event.y());
                List<ServerSelectionList.OnlineServerEntry> online =
                        ((ServerSelectionListAccessor) this.serverSelectionList).lazyloader$getOnlineServers();
                this.lazyloader$dropIndex = DragRenderHelper.computeInsertIndex(
                        this.serverSelectionList, event.y(), online.size()
                );
                return true;
            }
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.lazyloader$draggingServer != null) {
            boolean wasActive = this.lazyloader$dragActive;
            int fromIdx = this.lazyloader$dragStartIndex;
            int dropIdx = this.lazyloader$dropIndex;

            this.lazyloader$draggingServer = null;
            this.lazyloader$dragStartIndex = -1;
            this.lazyloader$dragActive = false;
            this.lazyloader$dropIndex = -1;

            if (wasActive && this.serverSelectionList != null) {
                ServerList servers = this.getServers();
                int size = servers.size();
                if (fromIdx >= 0 && fromIdx < size) {
                    int targetIdx = Math.max(0, Math.min(dropIdx, size));
                    if (targetIdx > fromIdx) {
                        targetIdx--;
                    }
                    if (targetIdx != fromIdx) {
                        int cur = fromIdx;
                        while (cur < targetIdx) {
                            servers.swap(cur, cur + 1);
                            cur++;
                        }
                        while (cur > targetIdx) {
                            servers.swap(cur, cur - 1);
                            cur--;
                        }
                        servers.save();
                        this.serverSelectionList.updateOnlineServers(servers);
                        List<ServerSelectionList.OnlineServerEntry> online =
                                ((ServerSelectionListAccessor) this.serverSelectionList).lazyloader$getOnlineServers();
                        if (targetIdx >= 0 && targetIdx < online.size()) {
                            this.serverSelectionList.setSelected(online.get(targetIdx));
                        }
                    }
                }
                return true;
            }
        }
        return super.mouseReleased(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if (this.lazyloader$dragActive && this.lazyloader$draggingServer != null && this.serverSelectionList != null) {
            List<ServerSelectionList.OnlineServerEntry> online =
                    ((ServerSelectionListAccessor) this.serverSelectionList).lazyloader$getOnlineServers();
            if (this.lazyloader$dropIndex >= 0 && !online.isEmpty()) {
                int y = DragRenderHelper.computeDropLineY(this.serverSelectionList, this.lazyloader$dropIndex, online.size());
                DragRenderHelper.renderDropLine(
                        graphics,
                        this.serverSelectionList.getRowLeft(),
                        this.serverSelectionList.getRowRight(),
                        y
                );
            }
            ServerData data = ((OnlineServerEntryAccessor) this.lazyloader$draggingServer).lazyloader$getServerData();
            DragRenderHelper.renderGhost(graphics, this.font, Component.literal(data.name), graphics.mouseX(), graphics.mouseY());
        }
    }
}
