package com.heavenmod.client;

import com.heavenmod.HeavenMod;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLoader;
import net.minecraft.client.render.entity.model.ModelWithHead;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Рисует ангельские крылья и нимб на всех мобах в измерении Рая. */
public class AngelFeatureRenderer extends FeatureRenderer<LivingEntity, EntityModel<LivingEntity>> {
    private static final Identifier TEXTURE = Identifier.of(HeavenMod.MOD_ID, "textures/entity/angel.png");
    private final ModelPart wings, left, right, halo;

    public AngelFeatureRenderer(FeatureRendererContext<LivingEntity, EntityModel<LivingEntity>> context, EntityModelLoader loader) {
        super(context);
        ModelPart root = loader.getModelPart(AngelModel.LAYER);
        this.wings = root.getChild("wings");
        this.left = wings.getChild("left");
        this.right = wings.getChild("right");
        this.halo = root.getChild("halo");
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, LivingEntity entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {
        if (!(entity instanceof MobEntity) || entity.isInvisible()) return;
        if (entity.getWorld().getRegistryKey() != HeavenMod.HEAVEN_WORLD) return;

        float h = entity.getHeight();
        float w = entity.getWidth();
        float baby = entity.isBaby() ? 0.6f : 1.0f;
        VertexConsumer vc = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));

        // Крылья
        float flap = MathHelper.sin(animationProgress * 0.25f) * 0.25f;
        left.yaw = -(0.5f + flap);
        right.yaw = 0.5f + flap;
        float ws = MathHelper.clamp(h / 1.8f, 0.4f, 2.5f) * baby;
        matrices.push();
        matrices.translate(0f, 1.501f - h * 0.7f, w * 0.35f);
        matrices.scale(ws, ws, ws);
        wings.render(matrices, vc, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();

        // Нимб
        float hs = MathHelper.clamp(w / 0.6f, 0.6f, 3.0f) * baby;
        halo.pivotY = -9f + MathHelper.sin(animationProgress * 0.1f) * 0.6f;
        matrices.push();
        if (getContextModel() instanceof ModelWithHead mh) {
            mh.getHead().rotate(matrices);
        } else {
            matrices.translate(0f, 1.501f - h, 0f);
        }
        matrices.scale(hs, hs, hs);
        halo.render(matrices, vc, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
