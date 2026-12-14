package com.example.smartphone.client;

import com.example.smartphone.PhoneMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the phone model (1.21.11 build) in front of any player whose phone is open. Tweak the three constants to taste. */
public final class PhoneWorldRender {
    private PhoneWorldRender() {}

    // Offsets in the player's body-local space: +X = their right, +Y = up, -Z = in front of them.
    private static final float RIGHT = 0.20f, UP = 1.15f, FORWARD = -0.40f, SCALE = 0.75f;
    private static boolean logged;

    public static void render(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity e = mc.level.getEntity(state.id);
        if (!(e instanceof Player p) || !PhoneClient.OPEN_PHONES.contains(p.getUUID())) return;
        if (p == mc.player && mc.options.getCameraType().isFirstPerson()) return;   // you see the screen itself

        try {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(180.0f - state.bodyRot));
            pose.translate(RIGHT, UP, FORWARD);
            pose.scale(SCALE, SCALE, SCALE);
            ItemStackRenderState irs = new ItemStackRenderState();        // built per call: never an ItemStack in <clinit>
            mc.getItemModelResolver().updateForTopItem(irs, new ItemStack(PhoneMod.PHONE_MODEL),
                    ItemDisplayContext.FIXED, mc.level, null, 0);
            irs.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        } catch (Throwable t) {                                            // renderer rethrows as a hard crash otherwise
            if (!logged) { logged = true; System.err.println("[smartphone] phone render failed: " + t); }
        }
    }
}
