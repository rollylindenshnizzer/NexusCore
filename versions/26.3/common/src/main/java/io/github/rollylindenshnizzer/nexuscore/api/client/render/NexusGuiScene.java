package io.github.rollylindenshnizzer.nexuscore.api.client.render;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.state.BlockDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class NexusGuiScene {
    private static RemotePlayer portrait;

    private NexusGuiScene() {}

    public static void renderStationaryWorkstation(GuiGraphicsExtractor graphics, BlockState state, ItemStack item, int centerX, int baseY, float size, float yawDegrees) {
        renderWorkstation(graphics, state, item, centerX, baseY, size, yawDegrees, 1.025F, 0, .43F, true);
    }

    public static void renderFloatingWorkstation(GuiGraphicsExtractor graphics, BlockState state, ItemStack item, int centerX, int baseY, float size, float yawDegrees, float itemHeight, float rotationDegrees) {
        renderWorkstation(graphics, state, item, centerX, baseY, size, yawDegrees, itemHeight, rotationDegrees, .6F, false);
    }

    private static void renderWorkstation(GuiGraphicsExtractor graphics, BlockState state, ItemStack item, int centerX, int baseY, float size, float yaw, float itemHeight, float spin, float itemScale, boolean flat) {
        if (size <= 0) return;
        var client = Minecraft.getInstance();
        var block = new BlockDisplayEntityRenderState();
        new BlockModelResolver(client.getModelManager()).update(block.blockModel, state, BlockDisplayContext.create());
        Matrix4f rotation = new Matrix4f().rotateX((float)Math.toRadians(24)).rotateY((float)Math.toRadians(yaw));
        configure(block, EntityTypes.BLOCK_DISPLAY, new Matrix4f(rotation).translate(-.5F, 0, -.5F));
        int extent = Math.max(1, (int)Math.ceil(size * Math.max(2, itemHeight + 1)));
        submit(graphics, block, centerX, baseY, size, extent);
        if (!item.isEmpty()) {
            var preview = new ItemDisplayEntityRenderState();
            client.getItemModelResolver().updateForTopItem(preview.item, item, ItemDisplayContext.FIXED, client.level, null, 0);
            Matrix4f transform = new Matrix4f(rotation).translate(0, itemHeight, 0).rotateY((float)Math.toRadians(spin));
            if (flat) transform.rotateX((float)-Math.PI / 2);
            configure(preview, EntityTypes.ITEM_DISPLAY, transform.scale(itemScale));
            submit(graphics, preview, centerX, baseY, size, extent);
        }
    }

    public static void renderItemPreview(GuiGraphicsExtractor graphics, ItemStack item, int centerX, int centerY, float size) {
        if (item.isEmpty() || size <= 0) return;
        var client = Minecraft.getInstance();
        var preview = new ItemDisplayEntityRenderState();
        client.getItemModelResolver().updateForTopItem(preview.item, item, ItemDisplayContext.FIXED, client.level, null, 0);
        configure(preview, EntityTypes.ITEM_DISPLAY, new Matrix4f().rotateX((float)Math.toRadians(12)).rotateY((float)Math.toRadians(24)));
        int extent = Math.max(1, (int)Math.ceil(size));
        graphics.entity(preview, size, new Vector3f(), new Quaternionf().rotateZ((float)Math.PI), null, centerX-extent, centerY-extent, centerX+extent, centerY+extent);
    }

    private static void configure(DisplayEntityRenderState state, EntityType<?> type, Matrix4f transform) {
        state.entityType = type;
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        state.boundingBoxWidth = 1;
        state.boundingBoxHeight = 1;
        state.renderState = new Display.RenderState(progress -> new Transformation(transform), Display.BillboardConstraints.FIXED, LightCoordsUtil.FULL_BRIGHT, progress -> 0, progress -> 0, -1);
    }

    private static void submit(GuiGraphicsExtractor graphics, DisplayEntityRenderState state, int centerX, int baseY, float size, int extent) {
        graphics.entity(state, size, new Vector3f(0, extent / size, 0), new Quaternionf().rotateZ((float)Math.PI), null, centerX-extent, baseY-2*extent, centerX+extent, baseY);
    }

    public static void renderPlayerPortrait(GuiGraphicsExtractor graphics, Player player, ItemStack heldTool, int centerX, int feetY, int scale) {
        renderPlayerPortrait(graphics, player, heldTool, centerX, feetY, scale, 205);
    }

    public static void renderPlayerPortrait(GuiGraphicsExtractor graphics, Player player, ItemStack heldTool, int centerX, int feetY, int scale, float facingDegrees) {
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
        var state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(portrait, 1);
        if (state instanceof ArmedEntityRenderState armed) {
            armed.currentSwing = heldTool.isEmpty() ? null : new LivingEntity.SwingDescription(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, 6);
            armed.swingAnimation = heldTool.isEmpty() ? 0F : 4F / 6F;
        }
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        state.nameTag = null;
        int halfWidth = Math.max(1, scale);
        int height = Math.max(1, (int) Math.ceil(scale * portrait.getBbHeight()));
        graphics.entity(state, scale, new Vector3f(0, portrait.getBbHeight() / 2, 0), new Quaternionf().rotateZ((float) Math.PI).rotateX((float) Math.toRadians(9)), null, centerX - halfWidth, feetY - height, centerX + halfWidth, feetY);
    }
}
