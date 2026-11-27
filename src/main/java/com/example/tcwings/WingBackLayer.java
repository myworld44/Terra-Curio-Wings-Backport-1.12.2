package com.example.tcwings;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class WingBackLayer implements LayerRenderer<AbstractClientPlayer> {
    private final RenderPlayer renderer;
    private final Map<String, WingGeoModel> models = new HashMap<String, WingGeoModel>();

    public WingBackLayer(RenderPlayer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        ItemStack chest = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if (!AttachWingsRecipe.hasWing(chest)) return;

        String wing = AttachWingsRecipe.getWingName(chest);
        WingGeoModel model = models.get(wing);
        if (model == null) {
            model = new WingGeoModel(wing);
            models.put(wing, model);
        }

        ModelPlayer body = (ModelPlayer) renderer.getMainModel();
        boolean airborne = !player.onGround;
        boolean flying = airborne && (player.capabilities.isFlying || player.isElytraFlying() || player.motionY > 0.08D);
        boolean gliding = airborne && !player.capabilities.isFlying && !player.isElytraFlying() && player.getEntityData().getBoolean("tcw_glide");
        float ticks = player.ticksExisted + partialTicks;

        GlStateManager.pushMatrix();
        body.bipedBody.postRender(scale);
        // Align the wing tops with the top of the torso and keep them close to the back.
        GlStateManager.translate(0.0F, 0.0F, 0.10F);
        GlStateManager.scale(0.75F, 0.75F, 0.75F);
        GlStateManager.enableRescaleNormal();
        GlStateManager.disableCull();
        Minecraft.getMinecraft().getTextureManager().bindTexture(
                new ResourceLocation(TCWings.MODID, "textures/items/" + wing + ".png"));
        model.render(scale, ticks, flying, gliding);
        GlStateManager.enableCull();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
