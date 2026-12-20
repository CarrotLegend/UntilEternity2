package com.untileternity2.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.untileternity2.UntilEternity2;
import com.untileternity2.blockentity.InfusionBlockEntity;
import com.untileternity2.registry.InfusionRegistration;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class InfusionRenderer implements BlockEntityRenderer<InfusionBlockEntity> {
    private static final float[] BEAM_COLOR = {0.16F, 1.0F, 0.96F};
    private final ItemRenderer itemRenderer;

    public InfusionRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(InfusionRegistration.DISPLAY.get(), InfusionRenderer::new);
    }

    @Override
    public void render(InfusionBlockEntity display, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Level level = display.getLevel();
        if (level == null) {
            return;
        }

        long time = level.getGameTime();
        ItemStack item = display.displayedItem();
        if (!item.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5, InfusionMotion.ITEM_HEIGHT, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(InfusionMotion.rotationDegrees(time, partialTick)));
            pose.scale(0.40F, 0.40F, 0.40F);
            itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, packedLight, OverlayTexture.NO_OVERLAY,
                    pose, buffers, level, 0);
            pose.popPose();
        }

        float strength = InfusionMotion.beamStrength(time, partialTick, display.beamStart());
        if (strength > 0.0F) {
            pose.pushPose();
            pose.translate(0.0, 1.0, 0.0);
            pose.scale(1.0F, 2.25F * strength, 1.0F);
            BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F,
                    time, 0, 1, BEAM_COLOR, 0.09F * strength, 0.18F * strength);
            pose.popPose();
        }
    }
}
