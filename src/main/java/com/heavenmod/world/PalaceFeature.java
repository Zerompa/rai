package com.heavenmod.world;

import com.heavenmod.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/** Небесный дворец: парящий постамент, колоннада, ступенчатая крыша, башни и шпиль. */
public class PalaceFeature extends Feature<DefaultFeatureConfig> {
    public PalaceFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    private static void box(StructureWorldAccess w, int cx, int cz, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int x = x1; x <= x2; x++)
            for (int y = y1; y <= y2; y++)
                for (int z = z1; z <= z2; z++)
                    w.setBlockState(m.set(cx + x, y, cz + z), s, Block.NOTIFY_LISTENERS);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess w = context.getWorld();
        BlockPos o = context.getOrigin();
        int by = o.getY() - 1;
        if (by < 50) return false;
        int cx = o.getX(), cz = o.getZ();

        BlockState air = Blocks.AIR.getDefaultState();
        BlockState stone = ModBlocks.CLOUD_STONE.getDefaultState();
        BlockState marble = ModBlocks.MARBLE.getDefaultState();
        BlockState bricks = ModBlocks.MARBLE_BRICKS.getDefaultState();
        BlockState pillar = ModBlocks.GOLDEN_PILLAR.getDefaultState();
        BlockState light = ModBlocks.HALO_LIGHT.getDefaultState();

        box(w, cx, cz, -11, by + 1, -11, 11, by + 20, 11, air);

        // Парящий постамент (перевёрнутая ступенчатая пирамида)
        for (int i = 0; i < 9; i++) {
            int r = Math.max(2, 10 - i);
            box(w, cx, cz, -r, by - i, -r, r, by - i, r, i == 0 ? bricks : stone);
        }
        box(w, cx, cz, -8, by, -8, 8, by, 8, marble);

        // Колоннада
        int[] p = {-7, -4, 0, 4, 7};
        for (int a : p) {
            for (int b : new int[]{-7, 7}) {
                box(w, cx, cz, a, by + 1, b, a, by + 8, b, pillar);
                box(w, cx, cz, b, by + 1, a, b, by + 8, a, pillar);
            }
        }
        // Алтарь и светильники
        box(w, cx, cz, -1, by + 1, -1, 1, by + 1, 1, bricks);
        box(w, cx, cz, 0, by + 2, 0, 0, by + 2, 0, light);
        for (int sx : new int[]{-5, 5}) for (int sz : new int[]{-5, 5}) box(w, cx, cz, sx, by + 8, sz, sx, by + 8, sz, light);

        // Ступенчатая крыша
        for (int k = 0; k < 5; k++) {
            int r = 8 - 2 * k;
            box(w, cx, cz, -r, by + 9 + k, -r, r, by + 9 + k, r, k % 2 == 0 ? bricks : marble);
        }
        box(w, cx, cz, 0, by + 14, 0, 0, by + 17, 0, pillar);
        box(w, cx, cz, 0, by + 18, 0, 0, by + 18, 0, light);

        // Угловые башни
        for (int sx : new int[]{-9, 9}) {
            for (int sz : new int[]{-9, 9}) {
                box(w, cx, cz, sx - 1, by + 1, sz - 1, sx + 1, by + 12, sz + 1, bricks);
                box(w, cx, cz, sx, by + 13, sz, sx, by + 15, sz, pillar);
                box(w, cx, cz, sx, by + 16, sz, sx, by + 16, sz, light);
            }
        }
        return true;
    }
}
