package com.heavenmod.client;

import com.heavenmod.HeavenMod;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class AngelModel {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of(HeavenMod.MOD_ID, "angel"), "main");

    public static TexturedModelData create() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData wings = root.addChild("wings", ModelPartBuilder.create(), ModelTransform.NONE);
        wings.addChild("left", ModelPartBuilder.create().uv(0, 0)
                .cuboid(0f, -8f, 0f, 14f, 16f, 1f), ModelTransform.NONE);
        wings.addChild("right", ModelPartBuilder.create().uv(0, 0).mirrored()
                .cuboid(-14f, -8f, 0f, 14f, 16f, 1f), ModelTransform.NONE);

        root.addChild("halo", ModelPartBuilder.create().uv(32, 0)
                .cuboid(-4f, 0f, -4f, 8f, 1f, 1f)
                .cuboid(-4f, 0f, 3f, 8f, 1f, 1f)
                .cuboid(-4f, 0f, -3f, 1f, 1f, 6f)
                .cuboid(3f, 0f, -3f, 1f, 1f, 6f), ModelTransform.pivot(0f, -9f, 0f));

        return TexturedModelData.of(data, 64, 32);
    }
}
