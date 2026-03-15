package com.ayydxn.luminescent.renderer;

import com.ayydxn.luminescent.core.UltralightView;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class UltralightViewRenderer
{
    private UltralightViewRenderer()
    {
    }

    public static void draw(DrawContext context, UltralightView view, int x, int y)
    {
        if (view == null || view.isDestroyed())
            return;

        draw(context, view, x, y, view.getWidth(), view.getHeight());
    }

    public static void draw(DrawContext context, UltralightView view,
                            int x, int y, int width, int height)
    {
        if (view == null || view.isDestroyed())
            return;

        drawFull(context, view.getTextureID(), x, y, width, height, view.getWidth(), view.getHeight(), 0xFFFFFFFF);
    }

    public static void drawTinted(DrawContext context, UltralightView view, int x, int y, int width, int height, int argbTint)
    {
        if (view == null || view.isDestroyed())
            return;

        drawFull(context, view.getTextureID(), x, y, width, height, view.getWidth(), view.getHeight(), argbTint);
    }

    public static void drawRegion(DrawContext context, UltralightView view, int destX, int destY, int destW, int destH, int srcX, int srcY, int srcW, int srcH)
    {
        if (view == null || view.isDestroyed())
            return;

        drawRegion(context, view.getTextureID(), destX, destY, destW, destH, srcX, srcY, srcW, srcH, view.getWidth(), view.getHeight());
    }

    public static void drawFull(DrawContext context, Identifier textureId, int x, int y, int width, int height, int texW, int texH, int argbTint)
    {
        applyTint(argbTint);

        context.drawTexture(textureId, x, y, width, height, 0.0f, 0.0f, texW, texH, texW, texH);

        resetTint();
    }

    public static void drawRegion(DrawContext context, Identifier textureID, int destX, int destY, int destW, int destH, int srcX, int srcY, int srcW, int srcH,
                                  int texW, int texH)
    {
        context.drawTexture(textureID, destX, destY, destW, destH, (float) srcX, (float) srcY, srcW, srcH, texW, texH);
    }

    public static void enableScissor(DrawContext drawContext, int x, int y, int width, int height)
    {
        drawContext.enableScissor(x, y, x + width, y + height);
    }

    public static void disableScissor(DrawContext drawContext)
    {
        drawContext.disableScissor();
    }

    private static void applyTint(int argb)
    {
        // fast-path: no-op for the common case
        if (argb == 0xFFFFFFFF)
            return;

        float a = ((argb >> 24) & 0xFF) / 255.0f;
        float r = ((argb >> 16) & 0xFF) / 255.0f;
        float g = ((argb >> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        RenderSystem.setShaderColor(r, g, b, a);
    }

    private static void resetTint()
    {
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
}
