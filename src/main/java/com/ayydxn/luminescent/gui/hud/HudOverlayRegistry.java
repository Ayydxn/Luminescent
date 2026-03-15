package com.ayydxn.luminescent.gui.hud;

import com.ayydxn.luminescent.LuminescentClientMod;
import com.google.common.collect.Maps;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class HudOverlayRegistry
{
    private static final HudOverlayRegistry INSTANCE = new HudOverlayRegistry();

    private final Map<Identifier, LuminescentHudOverlay> registeredOverlays = Maps.newLinkedHashMap();

    public void shutdown()
    {
        for (LuminescentHudOverlay overlay : registeredOverlays.values())
            overlay.destroy();

        registeredOverlays.clear();
    }

    public void register(LuminescentHudOverlay overlay)
    {
        Identifier overlayID = overlay.getID();

        LuminescentHudOverlay oldOverlay = this.registeredOverlays.remove(overlayID);
        if (oldOverlay != null)
        {
            oldOverlay.destroy();
            LuminescentClientMod.LOGGER.info("Replaced existing HUD overlay '{}'", overlay.getID().toString());
        }

        this.registeredOverlays.put(overlay.getID(), overlay);

        LuminescentClientMod.LOGGER.info("Registered HUD overlay '{}'", overlay.getID().toString());
    }

    public void unregister(LuminescentHudOverlay overlay)
    {
        LuminescentHudOverlay oldOverlay = this.registeredOverlays.remove(overlay.getID());
        if (oldOverlay != null)
        {
            oldOverlay.destroy();
            LuminescentClientMod.LOGGER.info("Unregistered HUD overlay '{}'", overlay.getID().toString());
        }
    }

    public void tick()
    {
        for (LuminescentHudOverlay overlay : this.registeredOverlays.values())
        {
            if (overlay.isInitialized() && overlay.getView() != null && !overlay.getView().isDestroyed())
            {
                try
                {
                    overlay.tick(overlay.getView());
                }
                catch (Exception exception)
                {
                    LuminescentClientMod.LOGGER.error("Error ticking HUD overlay '{}'", overlay.getID(), exception);
                }
            }
        }
    }

    public void render(DrawContext drawContext)
    {
        for (LuminescentHudOverlay hudOverlay : this.registeredOverlays.values())
        {
            hudOverlay.initialize();
            hudOverlay.render(drawContext);
        }
    }

    public static HudOverlayRegistry getInstance()
    {
        return INSTANCE;
    }

    public Collection<LuminescentHudOverlay> getRegisteredOverlays()
    {
        return Collections.unmodifiableCollection(this.registeredOverlays.values());
    }
}
