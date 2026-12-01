package io.github.rollylindenshnizzer.nexuscore.api.client.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NexusGuiScene {
    private static RemotePlayer portrait;

    private NexusGuiScene() {
    }

    public static void renderStationaryWorkstation(GuiGraphics graphics, BlockState state, ItemStack item, int centerX, int baseY, float size, float yawDegrees) {
        PoseStack pose = graphics.pose();
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.pushPose();
        pose.translate(centerX, baseY, 160);
        pose.scale(size, -size, size);
        pose.mulPose(Axis.XP.rotationDegrees(24));
        pose.mulPose(Axis.YP.rotationDegrees(yawDegrees));
        pose.translate(-.5, 0, -.5);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getBlockRenderer().renderSingleBlock(state, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.pushPose();
        pose.translate(.5, 1.025, .5);
        NexusItemPlacement.renderBrightOnSurface(item, pose, graphics.bufferSource(), minecraft.level, .43F);
        pose.popPose();
        graphics.flush();
        pose.popPose();
        Lighting.setupForFlatItems();
    }

    public static void renderFloatingWorkstation(GuiGraphics graphics, BlockState state, ItemStack item, int centerX, int baseY, float size, float yawDegrees, float itemHeight, float rotationDegrees) {
        PoseStack pose = graphics.pose();
        graphics.flush();
        Lighting.setupFor3DItems();
        pose.pushPose();
        pose.translate(centerX, baseY, 160);
        pose.scale(size, -size, size);
        pose.mulPose(Axis.XP.rotationDegrees(24));
        pose.mulPose(Axis.YP.rotationDegrees(yawDegrees));
        pose.translate(-.5, 0, -.5);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getBlockRenderer().renderSingleBlock(state, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.pushPose();
        pose.translate(.5, itemHeight, .5);
        pose.mulPose(Axis.YP.rotationDegrees(rotationDegrees));
        pose.scale(.6F, .6F, .6F);
        minecraft.getItemRenderer().renderStatic(item, net.minecraft.world.item.ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, graphics.bufferSource(), minecraft.level, 0);
        pose.popPose();
        graphics.flush();
        pose.popPose();
        Lighting.setupForFlatItems();
    }

    public static void renderPlayerPortrait(GuiGraphics graphics, Player player, ItemStack heldTool, int centerX, int feetY, int scale) {
        renderPlayerPortrait(graphics, player, heldTool, centerX, feetY, scale, 205);
    }

    public static void renderPlayerPortrait(GuiGraphics graphics, Player player, ItemStack heldTool, int centerX, int feetY, int scale, float facingDegrees) {
        if (player == null || !(player.level() instanceof ClientLevel clientLevel)) {
            return;
        }
        if (portrait == null || portrait.level() != clientLevel || !portrait.getUUID().equals(player.getUUID())) {
            portrait = new RemotePlayer(clientLevel, player.getGameProfile());
        }
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            portrait.setItemSlot(slot, slot == EquipmentSlot.MAINHAND ? heldTool.copy() : player.getItemBySlot(slot).copy());
        }
        portrait.setYRot(facingDegrees);
        portrait.yRotO = facingDegrees;
        portrait.yBodyRot = facingDegrees;
        portrait.yBodyRotO = facingDegrees;
        portrait.yHeadRot = facingDegrees + 12;
        portrait.yHeadRotO = facingDegrees + 12;
        portrait.setXRot(12);
        portrait.xRotO = 12;
        portrait.swingingArm = InteractionHand.MAIN_HAND;
        portrait.swingTime = heldTool.isEmpty() ? 0 : 4;
        portrait.swinging = !heldTool.isEmpty();
        graphics.flush();
        InventoryScreen.renderEntityInInventory(graphics, centerX, feetY, scale, new Vector3f(0, portrait.getBbHeight() / 2, 0), new Quaternionf().rotateZ((float) Math.PI).rotateX((float) Math.toRadians(9)), null, portrait);
        graphics.flush();
        Lighting.setupForFlatItems();
    }
}
