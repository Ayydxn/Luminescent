package com.ayydxn.luminescent.mixin.demo;

import com.ayydxn.luminescent.demo.ExampleScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen
{
    protected TitleScreenMixin(Text title)
    {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    public void addLuminescentTestScreenButton(CallbackInfo ci)
    {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Test"), (button) -> this.client.setScreen(new ExampleScreen()))
                .dimensions(this.width / 2 + 105, this.height / 4 + 48, 60, 20)
                .build());
    }
}
