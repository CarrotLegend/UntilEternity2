package com.untileternity2.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.untileternity2.UntilEternity2;
import com.untileternity2.blockentity.ShapingAltarBlockEntity;
import com.untileternity2.registry.ShapingRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ShapingAltarRenderer implements BlockEntityRenderer<ShapingAltarBlockEntity> {
    private static final float[] BEAM_COLOR = {0.69F, 0.90F, 1.0F};
    private final ItemRenderer itemRenderer;

    public ShapingAltarRenderer(BlockEntityRendererProvider.Context context) {
        itemRenderer = context.getItemRenderer();
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ShapingRegistration.ALTAR_ENTITY.get(), ShapingAltarRenderer::new);
    }

    @Override
    public void render(ShapingAltarBlockEntity altar, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int packedLight, int packedOverlay) {
        Level level = altar.getLevel();
        if (level == null) {
            return;
        }

        long time = level.getGameTime();
        int count = altar.inputCount();
        for (int i = 0; i < count; i++) {
            double angle = AltarMotion.angle(time, partialTick, i, count);
            pose.pushPose();
            pose.translate(AltarMotion.x(angle), AltarMotion.y(angle), AltarMotion.z(angle));
            pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            pose.scale(0.34F, 0.34F, 0.34F);
            itemRenderer.renderStatic(altar.displayedItem(i), ItemDisplayContext.FIXED, packedLight,
                    OverlayTexture.NO_OVERLAY, pose, buffers, level, i);
            pose.popPose();
        }

        float strength = AltarMotion.beamStrength(time, partialTick, altar.beamStartTick());
        if (strength > 0.0F) {
            pose.pushPose();
            pose.translate(0.0, 13.0 / 16.0, 0.0);
            pose.scale(1.0F, 1.65F * strength, 1.0F);
            BeaconRenderer.renderBeaconBeam(pose, buffers, BeaconRenderer.BEAM_LOCATION, partialTick, 1.0F,
                    time, 0, 1, BEAM_COLOR, 0.085F * strength, 0.16F * strength);
            pose.popPose();
        }
    }
}
