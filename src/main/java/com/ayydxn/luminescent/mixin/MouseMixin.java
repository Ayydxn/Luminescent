package com.ayydxn.luminescent.mixin;

import com.ayydxn.luminescent.gui.hud.HudOverlayRegistry;
import com.ayydxn.luminescent.gui.hud.LuminescentHudOverlay;
import com.ayydxn.luminescent.input.MouseInputHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin
{
    @Shadow
    @Final
    private MinecraftClient client;

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    public void fireUltralightMouseButtonEvent(long window, int button, int action, int mods, CallbackInfo ci)
    {
        for (LuminescentHudOverlay registeredOverlay : HudOverlayRegistry.getInstance().getRegisteredOverlays())
        {
            if (!registeredOverlay.shouldReceiveInput() || registeredOverlay.getView() == null)
                continue;

            double mouseX = ((Mouse) (Object) this).getX() / this.client.getWindow().getScaleFactor();
            double mouseY = ((Mouse) (Object) this).getY() / this.client.getWindow().getScaleFactor();

            // Translate to overlay-local coordinates
            int localX = (int) mouseX - registeredOverlay.getX(this.client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
            int localY = (int) mouseY - registeredOverlay.getY(this.client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
            boolean pressed = action == org.lwjgl.glfw.GLFW.GLFW_PRESS;

            MouseInputHandler.fireMouseButton(registeredOverlay.getView(), localX, localY, button, pressed);
        }
    }

    @Inject(method = "onCursorPos", at = @At("HEAD"))
    public void fireUltralightMouseMoveEvent(long window, double x, double y, CallbackInfo ci)
    {
        for (LuminescentHudOverlay registeredOverlay : HudOverlayRegistry.getInstance().getRegisteredOverlays())
        {
            if (!registeredOverlay.shouldReceiveInput() || registeredOverlay.getView() == null)
                continue;

            double scaleFactor = client.getWindow().getScaleFactor();
            int scaledX = (int) (x / scaleFactor);
            int scaledY = (int) (y / scaleFactor);

            int localX = scaledX - registeredOverlay.getX(client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
            int localY = scaledY - registeredOverlay.getY(client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());

            MouseInputHandler.fireMouseMoved(registeredOverlay.getView(), localX, localY);
        }
    }
}
