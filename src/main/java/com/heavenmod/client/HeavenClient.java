package com.heavenmod.client;

import com.heavenmod.ModBlocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.RenderLayer;

@SuppressWarnings({"rawtypes", "unchecked"})
public class HeavenClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.HEAVEN_PORTAL, RenderLayer.getTranslucent());
        EntityModelLayerRegistry.registerModelLayer(AngelModel.LAYER, AngelModel::create);

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            helper.register(new AngelFeatureRenderer((net.minecraft.client.render.entity.feature.FeatureRendererContext) renderer, ctx.getModelLoader()));
        });
    }
}
