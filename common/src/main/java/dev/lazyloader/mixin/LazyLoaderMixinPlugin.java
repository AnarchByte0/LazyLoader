package dev.lazyloader.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class LazyLoaderMixinPlugin implements IMixinConfigPlugin {
    private static final boolean HAS_LANGUAGE_RELOAD =
            LazyLoaderMixinPlugin.class.getClassLoader().getResource("jerozgen/languagereload/LanguageReload.class") != null;

    private static final Set<String> LANGUAGE_SCREEN_MIXINS = Set.of(
            "dev.lazyloader.mixin.LanguageSelectScreenMixin",
            "dev.lazyloader.mixin.LanguageSelectionListMixin",
            "dev.lazyloader.mixin.LanguageSelectionListEntryMixin"
    );

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (HAS_LANGUAGE_RELOAD && LANGUAGE_SCREEN_MIXINS.contains(mixinClassName)) {
            return false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
