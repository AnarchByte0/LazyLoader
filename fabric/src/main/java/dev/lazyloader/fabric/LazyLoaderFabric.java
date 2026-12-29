package dev.lazyloader.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lazyloader.LazyLoaderCommon;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;

@Environment(EnvType.CLIENT)
public class LazyLoaderFabric implements ClientModInitializer {
    private static KeyMapping quickLangKey;
    private static KeyMapping openConfigKey;

    @Override
    public void onInitializeClient() {
        LazyLoaderCommon.init(FabricLoader.getInstance().getConfigDir());

        quickLangKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.lazyloader.quick_language_toggle",
                InputConstants.KEY_F8,
                LazyLoaderCommon.CATEGORY
        ));

        openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.lazyloader.open_config",
                InputConstants.UNKNOWN.getValue(),
                LazyLoaderCommon.CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client ->
                LazyLoaderCommon.onClientTick(client, quickLangKey, openConfigKey)
        );
    }
}
