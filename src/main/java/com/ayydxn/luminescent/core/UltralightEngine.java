package com.ayydxn.luminescent.core;

import com.ayydxn.luminescent.LuminescentClientMod;
import com.ayydxn.luminescent.util.LuminescentConstants;
import net.minecraft.MinecraftVersion;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.lwjgl.ultralight.AppCore.*;
import static org.lwjgl.ultralight.Ultralight.*;

public class UltralightEngine
{
    private static UltralightEngine INSTANCE;

    private final AtomicBoolean isInitializedScheduled = new AtomicBoolean(false);

    private volatile boolean isInitialized;
    
    private long ulApp;
    private long ulRenderer;

    private UltralightEngine()
    {
    }

    public void scheduleInitialization()
    {
        this.isInitializedScheduled.set(true);
    }

    public void initialize()
    {
        if (this.isInitialized)
            return;

        /* -- Config -- */
        long cachePathString = ulCreateString(LuminescentConstants.ULTRALIGHT_CACHE_DIRECTORY.toString());
        long resourcePathPrefix = ulCreateString(LuminescentConstants.ULTRALIGHT_RESOURCES_DIRECTORY.toFile() + "/");

        long ulConfig = ulCreateConfig();
        ulConfigSetCachePath(ulConfig, cachePathString);
        ulConfigSetResourcePathPrefix(ulConfig, resourcePathPrefix);
        ulConfigSetFontHinting(ulConfig, kFontHinting_Smooth);

        ulDestroyString(cachePathString);
        ulDestroyString(resourcePathPrefix);

        /* -- App -- */
        long appSettings = ulCreateSettings();
        ulSettingsSetAppName(appSettings, ulCreateString("Minecraft " + MinecraftVersion.CURRENT.getName()));
        ulSettingsSetDeveloperName(appSettings, ulCreateString("Ayydxn"));

        this.ulApp = ulCreateApp(appSettings, ulConfig);
        this.ulRenderer = ulAppGetRenderer(this.ulApp);

        ulDestroySettings(appSettings);
        ulDestroyConfig(ulConfig);

        this.isInitialized = true;

        LuminescentClientMod.LOGGER.info("Successfully initialized the Ultralight engine!");
    }

    public void tick()
    {
        // Delays initialization until the first client tick.
        // This is so that we only initialize when the render thread is 100% ready.
        if (this.isInitializedScheduled.get() && !this.isInitialized)
        {
            this.initialize();

            this.isInitializedScheduled.set(false);
        }

        if (!this.isInitialized)
            return;

        ulUpdate(this.ulRenderer);
        ulRefreshDisplay(this.ulRenderer, 0);
        ulRender(this.ulRenderer);
    }

    public void shutdown()
    {
        ulDestroyApp(this.ulApp);

        this.isInitialized = false;
    }

    public static UltralightEngine getInstance()
    {
        if (INSTANCE == null)
            INSTANCE = new UltralightEngine();

        return INSTANCE;
    }
}
