package dev.lazyloader.mixin;

import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;
import java.util.function.Consumer;

@Mixin(PackSelectionModel.class)
public interface PackSelectionModelAccessor {
    @Accessor("selected")
    List<Pack> lazyloader$getSelected();

    @Accessor("unselected")
    List<Pack> lazyloader$getUnselected();

    @Accessor("repository")
    PackRepository lazyloader$getRepository();

    @Accessor("onListChanged")
    Consumer<PackSelectionModel.EntryBase> lazyloader$getOnListChanged();

    @Invoker("updateRepoSelectedList")
    void lazyloader$updateRepoSelectedList();
}
