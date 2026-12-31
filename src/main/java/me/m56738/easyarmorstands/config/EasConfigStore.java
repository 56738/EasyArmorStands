package me.m56738.easyarmorstands.config;

import org.jspecify.annotations.Nullable;

public interface EasConfigStore {
    EasConfig get();

    EasConfig load();

    void save(EasConfig config);

    final class Holder {
        private static volatile @Nullable EasConfigStore instance;

        private Holder() {
        }

        public static @Nullable EasConfigStore get() {
            return instance;
        }

        public static void set(@Nullable EasConfigStore store) {
            instance = store;
        }
    }
}
