package dev.lazyloader.mixin;

import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ServerSelectionList.class)
public interface ServerSelectionListAccessor {
    @Accessor("onlineServers")
    List<ServerSelectionList.OnlineServerEntry> lazyloader$getOnlineServers();
}
