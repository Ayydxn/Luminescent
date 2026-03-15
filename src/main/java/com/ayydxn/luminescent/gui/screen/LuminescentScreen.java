package com.ayydxn.luminescent.gui.screen;

import com.ayydxn.luminescent.core.UltralightEngine;
import com.ayydxn.luminescent.core.UltralightView;
import com.ayydxn.luminescent.input.KeyboardInputHandler;
import com.ayydxn.luminescent.input.MouseInputHandler;
import com.ayydxn.luminescent.renderer.UltralightViewRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.Objects;

import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;

public abstract class LuminescentScreen extends Screen
{
    protected UltralightView view;

    private final boolean isTransparent;

    protected LuminescentScreen(Text title, boolean isTransparent)
    {
        super(title);

        this.isTransparent = isTransparent;
    }

    protected LuminescentScreen(Text title)
    {
        this(title, false);
    }

    protected abstract void onInit(UltralightView view);

    @Override
    protected final void init()
    {
        super.init();

        int scaleFactor = (int) Objects.requireNonNull(this.client).getWindow().getScaleFactor();
        int physicalWidth = this.width * scaleFactor;
        int physicalHeight = this.height * scaleFactor;

        if (this.view == null)
        {
            this.view = UltralightEngine.getInstance().createView(this.width, this.height, this.isTransparent);
            this.onInit(this.view);
        }
        else if (this.view.getWidth() != physicalWidth || this.view.getHeight() != physicalHeight)
        {
            this.view.resize(physicalWidth, physicalHeight);
        }
    }

    @Override
    public void close()
    {
        if (this.view != null)
        {
            this.view.destroy();
            this.view = null;
        }

        super.close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        if (!this.isTransparent)
            this.renderBackground(context);

        if (this.view != null && !this.view.isDestroyed())
            UltralightViewRenderer.draw(context, this.view, 0, 0, this.width, this.height);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers)
    {
        // Let Escape close the screen via vanilla logic first
        if (keyCode == GLFW_KEY_ESCAPE && this.shouldCloseOnEsc())
        {
            this.close();

            return true;
        }

        if (this.view != null)
            KeyboardInputHandler.fireKeyEvent(this.view, keyCode, scanCode, modifiers, true);

        return true; // Consume the event. We don't to do any of the vanilla logic.
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers)
    {
        if (this.view != null)
            KeyboardInputHandler.fireKeyEvent(this.view, keyCode, scanCode, modifiers, false);

        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers)
    {
        if (this.view != null)
            KeyboardInputHandler.fireCharEvent(this.view, chr, modifiers);

        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        if (this.view != null)
            MouseInputHandler.fireMouseButton(this.view, (int) mouseX, (int) mouseY, button, true);

        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        if (this.view != null)
            MouseInputHandler.fireMouseButton(this.view, (int) mouseX, (int) mouseY, button, false);

        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY)
    {
        if (this.view != null)
            MouseInputHandler.fireMouseMoved(this.view, (int) mouseX, (int) mouseY);

        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount)
    {
        if (this.view != null)
            MouseInputHandler.fireScroll(this.view, 0, -amount);

        return true;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY)
    {
        if (this.view != null)
            MouseInputHandler.fireMouseMoved(this.view, (int) mouseX, (int) mouseY);
    }

    @Override
    public boolean shouldCloseOnEsc()
    {
        return true;
    }

    @Override
    public boolean shouldPause()
    {
        return true;
    }
}
