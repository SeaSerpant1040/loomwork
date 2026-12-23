package io.github.seaserpant1040.loomwork.platform;

import java.nio.file.Path;
import java.util.ServiceLoader;

public interface PlatformHelper {
    PlatformHelper INSTANCE = ServiceLoader.load(PlatformHelper.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No Loomwork PlatformHelper found!"));

    String getPlatformName();
    boolean isModLoaded(String modId);
    boolean isDevelopmentEnvironment();
    Path getConfigDirectory();
}
