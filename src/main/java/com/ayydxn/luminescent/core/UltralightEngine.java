package com.ayydxn.luminescent.core;

import com.ayydxn.luminescent.LuminescentClientMod;
import com.ayydxn.luminescent.util.LuminescentConstants;
import com.google.common.collect.Lists;
import net.minecraft.MinecraftVersion;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.lwjgl.ultralight.AppCore.*;
import static org.lwjgl.ultralight.Ultralight.*;

public class UltralightEngine
{
    private static UltralightEngine INSTANCE;

    private final List<UltralightView> views = Lists.newArrayList();
    private final AtomicBoolean isInitializedScheduled = new AtomicBoolean(false);

    private volatile boolean isInitialized;

    private long ulApp;
    private long ulRenderer;
    private long ulDefaultSession;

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
        this.ulDefaultSession = ulDefaultSession(this.ulRenderer);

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

        synchronized (this.views)
        {
            for (UltralightView view : this.views)
            {
                if (!view.isDestroyed())
                    view.update();
            }

            this.views.removeIf(UltralightView::isDestroyed);
        }
    }

    public void shutdown()
    {
        ulDestroyApp(this.ulApp);

        this.isInitialized = false;
    }

    public UltralightView createView(int width, int height, boolean isTransparent)
    {
        if (!this.isInitialized)
            throw new IllegalStateException("Attempted to create a view when Ultralight wasn't initialized!");

        UltralightView view = new UltralightView(this, width, height, isTransparent);
        this.views.add(view);

        return view;
    }

    public static UltralightEngine getInstance()
    {
        if (INSTANCE == null)
            INSTANCE = new UltralightEngine();

        return INSTANCE;
    }

    public long getRenderer()
    {
        return this.ulRenderer;
    }

    public long getDefaultSession()
    {
        return this.ulDefaultSession;
    }
}
