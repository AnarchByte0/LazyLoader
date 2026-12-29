package dev.lazyloader.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.lazyloader.screen.LazyLoaderConfigScreen;

public class ModMenuCompat implements ModMenuApi {
    @Override
    public ConfigScreenFactory<LazyLoaderConfigScreen> getModConfigScreenFactory() {
        return LazyLoaderConfigScreen::new;
    }
}
