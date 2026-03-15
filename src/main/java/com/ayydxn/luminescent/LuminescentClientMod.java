package com.ayydxn.luminescent;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;

@Environment(EnvType.CLIENT)
public class LuminescentClientMod implements ClientModInitializer
{
    public static final Logger LOGGER = (Logger) LogManager.getLogger("Luminescent");

    @Override
    public void onInitializeClient()
    {
        LOGGER.info("Initializing Luminescent... (Version: {})", FabricLoader.getInstance().getModContainer("luminescent").orElseThrow()
                .getMetadata().getVersion().getFriendlyString());
    }
}