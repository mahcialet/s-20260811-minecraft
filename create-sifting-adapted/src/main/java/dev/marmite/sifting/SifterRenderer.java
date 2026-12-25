package dev.marmite.sifting;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = SiftingMod.ID, value = Dist.CLIENT)
final class SifterRenderer implements BlockEntityRenderer<SifterEntity, SifterRenderer.State> {
    private final ItemModelResolver models;

    SifterRenderer(BlockEntityRendererProvider.Context context) {
        models = context.itemModelResolver();
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(SiftingMod.SIFTER_ENTITY.get(), SifterRenderer::new);
        event.registerBlockEntityRenderer(SiftingMod.BRASS_ENTITY.get(), SifterRenderer::new);
    }

    static final class State extends BlockEntityRenderState {
        final ItemStackRenderState mesh = new ItemStackRenderState();
        final ItemStackRenderState material = new ItemStackRenderState();
        float shake;
    }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(SifterEntity entity, State state, float partialTick,
            Vec3 camera, ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, overlay);
        var level = entity.getLevel();
        var mesh = entity.meshForRender();
        var input = entity.inputForRender();
        int seed = entity.getBlockPos().hashCode();
        models.updateForTopItem(state.mesh, mesh, ItemDisplayContext.NONE, level, null, seed);
        models.updateForTopItem(state.material, mesh.isEmpty() ? net.minecraft.world.item.ItemStack.EMPTY : input,
            ItemDisplayContext.GROUND, level, null, seed);
        state.shake = level == null || input.isEmpty() || entity.getSpeed() == 0 ? 0
            : (float) Math.sin((level.getGameTime() + partialTick) * entity.getSpeed() / 64.0) * 0.025F;
    }

    @Override public void submit(State state, PoseStack poses, SubmitNodeCollector nodes, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(0.5, 1.22 + state.shake, 0.5);
        poses.scale(0.82F, 0.82F, 0.82F);
        state.mesh.submit(poses, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poses.popPose();

        poses.pushPose();
        poses.translate(0.5 + state.shake, 0.85 + state.shake, 0.5);
        poses.scale(0.65F, 0.65F, 0.65F);
        state.material.submit(poses, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poses.popPose();
    }
}
