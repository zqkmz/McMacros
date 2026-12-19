package com.mcmacros.macro.client;

import java.io.File;

/**
 * Service for locating the McMacros configuration directory. McMacros loads a
 * provider through {@link java.util.ServiceLoader}; the bundled Fabric and
 * NeoForge providers return a child named {@code mcMacros}.
 * <pre>
 * const ConfigFolder = Java.type("com.mcmacros.macro.client.ConfigFolder");
 * const ServiceLoader = Java.type("java.util.ServiceLoader");
 * const provider = ServiceLoader.load(ConfigFolder.class).findFirst();
 * if (provider.isPresent()) Chat.log(provider.get().getFolder());
 * </pre>
 */
public interface ConfigFolder {
    /**
     * Returns the provider's McMacros configuration directory.
     * @return the configured directory
     */
    File getFolder();

}
