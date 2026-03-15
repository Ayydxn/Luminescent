package com.ayydxn.luminescent.util;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public class LuminescentConstants
{
    public static final Path ULTRALIGHT_RESOURCES_DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("luminescent/ultralight");
    public static final Path ULTRALIGHT_CACHE_DIRECTORY = FabricLoader.getInstance().getGameDir().resolve("luminescent/ultralight/cache");
}
