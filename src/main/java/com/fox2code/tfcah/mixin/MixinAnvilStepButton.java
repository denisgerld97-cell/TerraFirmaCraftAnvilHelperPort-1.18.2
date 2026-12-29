package com.fox2code.tfcah.mixin;

import com.fox2code.tfcah.client.TerraFirmaCraftAnvilHelperClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.dries007.tfc.client.screen.button.AnvilStepButton;
import net.dries007.tfc.common.capabilities.forge.ForgeStep;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilStepButton.class)
public abstract class MixinAnvilStepButton extends Button {
    @Shadow(remap = false)
    @Final
    private ForgeStep step;

    public MixinAnvilStepButton(int x, int y, int width, int height, Component title, OnPress onPress) {
        super(x, y, width, height, title, onPress);
    }

    @Inject(method = "renderButton", at = @At("TAIL"))
    private void tfcah$onRenderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (TerraFirmaCraftAnvilHelperClient.shouldGlow(this.step)) {
            TerraFirmaCraftAnvilHelperClient.drawYellowBlinkBorder(poseStack, this.x, this.y, this.width, this.height);
        }
    }
}
