package com.heavenmod;

import com.heavenmod.world.AngelHover;
import com.heavenmod.world.PalaceFeature;
import com.heavenmod.world.PortalFrame;
import com.heavenmod.world.PortalHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;

public class HeavenMod implements ModInitializer {
    public static final String MOD_ID = "heaven";
    public static final RegistryKey<World> HEAVEN_WORLD =
            RegistryKey.of(RegistryKeys.WORLD, Identifier.of(MOD_ID, "heaven"));

    @Override
    public void onInitialize() {
        ModBlocks.register();

        Registry.register(Registries.FEATURE, Identifier.of(MOD_ID, "palace"),
                new PalaceFeature(DefaultFeatureConfig.CODEC));

        // Портал: заливаем рамку из светокамня водой
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!stack.isOf(Items.WATER_BUCKET) || player.isSpectator()) return ActionResult.PASS;
            BlockPos clicked = hit.getBlockPos();
            if (!world.getBlockState(clicked).isOf(Blocks.GLOWSTONE)) return ActionResult.PASS;
            BlockPos target = clicked.offset(hit.getSide());
            PortalFrame frame = PortalFrame.find(world, target);
            if (frame == null) return ActionResult.PASS;
            if (!world.isClient) {
                frame.fill(world);
                world.playSound(null, target, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.BLOCKS, 1.0f, 1.5f);
            }
            return ActionResult.SUCCESS;
        });

        // Каждый тик в Раю: мобы парят, игроки не падают в бездну
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey() != HEAVEN_WORLD) return;
            for (Entity e : world.iterateEntities()) {
                if (e instanceof MobEntity m && m.isAlive()) AngelHover.tick(world, m);
            }
            for (ServerPlayerEntity p : world.getPlayers()) {
                if (p.getY() < 0) PortalHandler.sendToHeaven(p);
            }
        });
    }
}
