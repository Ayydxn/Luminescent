package com.ayydxn.luminescent;

import com.ayydxn.luminescent.core.UltralightEngine;
import com.ayydxn.luminescent.demo.ExampleHUDOverlay;
import com.ayydxn.luminescent.gui.hud.HudOverlayRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;

@Environment(EnvType.CLIENT)
public class LuminescentClientMod implements ClientModInitializer
{
    public static final Logger LOGGER = (Logger) LogManager.getLogger("Luminescent");
    public static final String MOD_ID = "luminescent";

    @Override
    public void onInitializeClient()
    {
        LOGGER.info("Initializing Luminescent... (Version: {})", FabricLoader.getInstance().getModContainer("luminescent").orElseThrow()
                .getMetadata().getVersion().getFriendlyString());

        UltralightEngine.getInstance().scheduleInitialization();

        HudOverlayRegistry.getInstance().register(new ExampleHUDOverlay());

        this.registerEvents();
    }

    private void registerEvents()
    {
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> HudOverlayRegistry.getInstance().render(drawContext));

        ClientTickEvents.END_CLIENT_TICK.register(client ->
        {
            UltralightEngine.getInstance().tick();
            HudOverlayRegistry.getInstance().tick();
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client ->
        {
            LOGGER.info("Shutting down Ultralight...");

            HudOverlayRegistry.getInstance().shutdown();
            UltralightEngine.getInstance().shutdown();
        });
    }
}