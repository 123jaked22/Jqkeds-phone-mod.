package com.example.smartphone.mixin;

import com.example.smartphone.client.PhoneWorldRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    // require = 0: if the target signature differs in your exact 26.2 jar this logs and skips instead of crashing.
    @Inject(method = "submit", at = @At("TAIL"), require = 0)
    private void smartphone$drawPhone(LivingEntityRenderState state, PoseStack pose,
                                      SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        PhoneWorldRender.render(state, pose, collector);
    }
}
