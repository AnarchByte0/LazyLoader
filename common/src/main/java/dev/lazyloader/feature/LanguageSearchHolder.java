package dev.lazyloader.feature;

import dev.lazyloader.mixin.LanguageSelectionListAccessor;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicReference;

public interface LanguageSearchHolder {
    AtomicReference<WeakReference<Object>> ACTIVE_LIST = new AtomicReference<>(new WeakReference<>(null));

    String lazyloader$getLastQuery();

    static void setActiveList(Object list) {
        ACTIVE_LIST.set(new WeakReference<>(list));
    }

    static void refreshActiveList() {
        Object list = ACTIVE_LIST.get().get();
        if (list instanceof LanguageSelectionListAccessor accessor) {
            String query = list instanceof LanguageSearchHolder holder ? holder.lazyloader$getLastQuery() : "";
            accessor.lazyloader$filterEntries(query);
        }
    }
}
