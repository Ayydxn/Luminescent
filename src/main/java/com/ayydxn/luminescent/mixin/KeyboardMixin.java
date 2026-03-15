package com.ayydxn.luminescent.mixin;

import com.ayydxn.luminescent.gui.screen.LuminescentScreen;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static org.lwjgl.glfw.GLFW.*;

@Mixin(Keyboard.class)
public class KeyboardMixin
{
    @Shadow
    @Final
    private MinecraftClient client;

    /**
     * Cancels Minecraft's full {@link Keyboard#onKey onKey} handling — which would fire game-level bindings (E, T, F3, etc.) after dispatching to the screen —
     * and re-dispatch only to the screen ourselves so the Ultralight UI receives every keystroke.
     */
    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    public void fireLuminescentScreenKeyEvent(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci)
    {
        if (!(client.currentScreen instanceof LuminescentScreen))
            return;

        switch (action)
        {
            case GLFW_PRESS, GLFW_REPEAT -> client.currentScreen.keyPressed(key, scancode, modifiers);
            case GLFW_RELEASE -> client.currentScreen.keyReleased(key, scancode, modifiers);
        }

        ci.cancel();
    }
}
