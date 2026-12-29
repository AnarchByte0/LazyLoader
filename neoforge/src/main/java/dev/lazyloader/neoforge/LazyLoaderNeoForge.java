package dev.lazyloader.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lazyloader.LazyLoaderCommon;
import dev.lazyloader.screen.LazyLoaderConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = LazyLoaderCommon.MOD_ID, dist = Dist.CLIENT)
public class LazyLoaderNeoForge {
    private static KeyMapping quickLangKey;
    private static KeyMapping openConfigKey;

    public LazyLoaderNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        LazyLoaderCommon.init(FMLPaths.CONFIGDIR.get());

        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (mc, parent) -> new LazyLoaderConfigScreen(parent));

        modEventBus.addListener(this::onRegisterKeyMappings);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(LazyLoaderCommon.CATEGORY);

        quickLangKey = new KeyMapping(
                "key.lazyloader.quick_language_toggle",
                InputConstants.KEY_F8,
                LazyLoaderCommon.CATEGORY
        );
        openConfigKey = new KeyMapping(
                "key.lazyloader.open_config",
                InputConstants.UNKNOWN.getValue(),
                LazyLoaderCommon.CATEGORY
        );

        event.register(quickLangKey);
        event.register(openConfigKey);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        LazyLoaderCommon.onClientTick(Minecraft.getInstance(), quickLangKey, openConfigKey);
    }
}
