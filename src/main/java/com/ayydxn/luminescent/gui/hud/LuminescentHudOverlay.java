package com.ayydxn.luminescent.gui.hud;

import com.ayydxn.luminescent.core.UltralightEngine;
import com.ayydxn.luminescent.core.UltralightView;
import com.ayydxn.luminescent.renderer.UltralightViewRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public abstract class LuminescentHudOverlay
{
    private final Identifier id;

    protected UltralightView view;

    private boolean isInitialized = false;
    private boolean isVisible = true;

    protected LuminescentHudOverlay(Identifier overlayID)
    {
        this.id = overlayID;
    }

    protected abstract void onInit(UltralightView view);

    final void initialize()
    {
        if (this.isInitialized)
            return;

        MinecraftClient client = MinecraftClient.getInstance();
        int width = this.getWidth(client.getWindow().getScaledWidth()) * this.getScaleFactor();
        int height = this.getHeight(client.getWindow().getScaledHeight()) * this.getScaleFactor();

        this.view = UltralightEngine.getInstance().createView(width, height, true);
        this.onInit(view);

        this.isInitialized = true;
    }

    final void destroy()
    {
        if (this.view != null)
        {
            this.view.destroy();
            this.view = null;
        }

        this.isInitialized = false;
    }

    public void tick(UltralightView view)
    {
    }

    final void render(DrawContext context)
    {
        if (!this.isVisible || !this.isInitialized || this.view == null || this.view.isDestroyed())
            return;

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth  = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int logicalWidth  = this.getWidth(screenWidth);
        int logicalHeight = this.getHeight(screenHeight);
        int physicalWidth = logicalWidth * this.getScaleFactor();
        int physicalHeight = logicalHeight * this.getScaleFactor();
        int x = this.getX(screenWidth, screenHeight);
        int y = this.getY(screenWidth, screenHeight);

        if (this.view.getWidth() != physicalWidth || this.view.getHeight() != physicalHeight)
            this.view.resize(physicalWidth, physicalHeight);

        UltralightViewRenderer.enableScissor(context, x, y, logicalWidth, logicalHeight);
        UltralightViewRenderer.draw(context, this.view, x, y, logicalWidth, logicalHeight);
        UltralightViewRenderer.disableScissor(context);
    }

    public boolean shouldReceiveInput()
    {
        return false;
    }

    private int getScaleFactor()
    {
        return (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
    }

    // -----------------------------------------------------------------------
    // Position and size — override these for custom placement
    // -----------------------------------------------------------------------

    /**
     * Left edge of the overlay in screen pixels.
     * Default: 0 (full-screen overlay).
     */
    public int getX(int screenWidth, int screenHeight)
    {
        return 0;
    }

    /**
     * Top edge of the overlay in screen pixels.
     * Default: 0 (full-screen overlay).
     */
    public int getY(int screenWidth, int screenHeight)
    {
        return 0;
    }

    /**
     * Width of the overlay in pixels.
     * Default: full screen width.
     */
    public int getWidth(int screenWidth)
    {
        return screenWidth;
    }

    /**
     * Height of the overlay in pixels.
     * Default: full screen height.
     */
    public int getHeight(int screenHeight)
    {
        return screenHeight;
    }

    public Identifier getID()
    {
        return this.id;
    }

    public UltralightView getView()
    {
        return this.view;
    }

    public boolean isInitialized()
    {
        return this.isInitialized;
    }

    public boolean isVisible()
    {
        return this.isVisible;
    }

    public void setVisible(boolean visible)
    {
        this.isVisible = visible;
    }
}
