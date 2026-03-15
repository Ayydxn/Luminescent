package com.ayydxn.luminescent.core;

import com.ayydxn.luminescent.LuminescentClientMod;
import com.ayydxn.luminescent.util.FFICalls;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.apache.commons.io.IOUtils;
import org.lwjgl.system.MemoryUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.UUID;

import static org.lwjgl.ultralight.Ultralight.*;

public final class UltralightView
{
    private final Identifier textureID;
    private final long handle;

    private NativeImage nativeImage;
    private NativeImageBackedTexture nativeImageBackedTexture;
    private boolean hasBeenDestroyed = false;
    private int width;
    private int height;

    UltralightView(UltralightEngine ulEngine, int width, int height, boolean isTransparent)
    {
        this.textureID = Identifier.of(LuminescentClientMod.MOD_ID, "view/" + UUID.randomUUID().toString().replace("-", ""));
        this.width = width;
        this.height = height;

        long viewConfig = ulCreateViewConfig();
        ulViewConfigSetIsAccelerated(viewConfig, false);
        ulViewConfigSetIsTransparent(viewConfig, isTransparent);
        ulViewConfigSetEnableJavaScript(viewConfig, true);
        ulViewConfigSetEnableImages(viewConfig, true);
        FFICalls.ulViewConfigSetInitialDeviceScale(viewConfig, 1.0d);

        this.handle = ulCreateView(ulEngine.getRenderer(), width, height, viewConfig, ulEngine.getDefaultSession());
        if (this.handle == MemoryUtil.NULL)
            throw new RuntimeException("Failed to create Ultralight view!");

        ulDestroyViewConfig(viewConfig);

        this.allocateMinecraftTexture(width, height);
    }

    public void update()
    {
        if (this.hasBeenDestroyed || this.handle == MemoryUtil.NULL)
            return;

        if (this.nativeImage == null || this.nativeImageBackedTexture == null)
        {
            LuminescentClientMod.LOGGER.warn("Ultralight view update was skipped - nativeImage is null");
            return;
        }

        long viewSurface = ulViewGetSurface(this.handle);
        if (viewSurface == MemoryUtil.NULL)
            return;

        long bitmap = ulBitmapSurfaceGetBitmap(viewSurface);
        if (bitmap == MemoryUtil.NULL)
            return;

        int bitmapWidth = ulBitmapGetWidth(bitmap);
        int bitmapHeight = ulBitmapGetHeight(bitmap);

        if (bitmapWidth != width || bitmapHeight != height)
        {
            //this.width = bitmapWidth;
            //this.height = bitmapHeight;

            this.allocateMinecraftTexture(bitmapWidth, bitmapHeight);

            return;
        }

        long bitmapPixels = ulBitmapLockPixels(bitmap);
        if (bitmapPixels == MemoryUtil.NULL)
            return;

        try
        {
            this.copyViewPixelsToNativeImage(bitmapPixels, ulBitmapGetRowBytes(bitmap), bitmapWidth, bitmapHeight);
        }
        finally
        {
            ulBitmapUnlockPixels(bitmap);
        }

        ulSurfaceClearDirtyBounds(viewSurface);

        this.nativeImageBackedTexture.upload();
    }

    public void destroy()
    {
        if (this.hasBeenDestroyed)
            return;

        ulDestroyView(this.handle);

        this.hasBeenDestroyed = true;
    }

    public void loadURL(String url)
    {
        long urlString = ulCreateString(url);

        ulViewLoadURL(this.handle, urlString);

        ulDestroyString(urlString);
    }

    public void loadHTML(Identifier htmlFile)
    {
        try
        {
            BufferedReader bufferedReader = MinecraftClient.getInstance().getResourceManager()
                    .getResource(htmlFile)
                    .orElseThrow()
                    .getReader();

            long htmlString = ulCreateString(IOUtils.toString(bufferedReader));
            ulViewLoadHTML(this.handle, htmlString);

            ulDestroyString(htmlString);
        }
        catch (IOException exception)
        {
            LuminescentClientMod.LOGGER.error("Failed to load HTML from resource file '{}'!", htmlFile, exception);
        }
    }

    public void loadHTML(String html)
    {
        long htmlString = ulCreateString(html);
        ulViewLoadHTML(this.handle, htmlString);

        ulDestroyString(htmlString);
    }

    public void resize(int newWidth, int newHeight)
    {
        if (this.hasBeenDestroyed)
            throw new IllegalStateException("Cannot resize a destroyed view!");

        if (this.width == newWidth && this.height == newHeight)
            return;

        this.width = newWidth;
        this.height = newHeight;

        ulViewResize(this.handle, this.width, this.height);

        this.allocateMinecraftTexture(newWidth, newHeight);
    }

    private void allocateMinecraftTexture(int width, int height)
    {
        MinecraftClient client = MinecraftClient.getInstance();

        if (this.nativeImageBackedTexture != null)
        {
            client.getTextureManager().destroyTexture(this.textureID);

            this.nativeImageBackedTexture.close();
        }

        if (this.nativeImage != null)
            this.nativeImage.close();

        this.nativeImage = new NativeImage(NativeImage.Format.RGBA, width, height, false);
        this.nativeImageBackedTexture = new NativeImageBackedTexture(this.nativeImage);

        client.getTextureManager().registerTexture(this.textureID, this.nativeImageBackedTexture);
    }

    private void copyViewPixelsToNativeImage(long viewPixels, int rowBytes, int width, int height)
    {
        if (this.nativeImage == null || this.nativeImageBackedTexture == null)
            return;

        ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(viewPixels, rowBytes * height);

        for (int y = 0; y < height; y++)
        {
            int rowOffset = y * rowBytes;

            for (int x = 0; x < width; x++)
            {
                int offset = rowOffset + x * 4;
                int blue = Byte.toUnsignedInt(byteBuffer.get(offset));
                int green = Byte.toUnsignedInt(byteBuffer.get(offset + 1));
                int red = Byte.toUnsignedInt(byteBuffer.get(offset + 2));
                int alpha = Byte.toUnsignedInt(byteBuffer.get(offset + 3));

                this.nativeImage.setColor(x, y, (alpha << 24) | (blue << 16) | (green << 8) | red);
            }
        }
    }

    public Identifier getTextureID()
    {
        return this.textureID;
    }

    public long getHandle()
    {
        return this.handle;
    }

    public boolean isDestroyed()
    {
        return this.hasBeenDestroyed;
    }

    public int getWidth()
    {
        return this.width;
    }

    public int getHeight()
    {
        return this.height;
    }
}
