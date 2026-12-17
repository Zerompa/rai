package com.heavenmod.world;

import com.heavenmod.ModBlocks;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Прямоугольная рамка из светокамня (как портал в Незер, но от 2x3 до 21x21). */
public record PortalFrame(BlockPos origin, Direction.Axis axis, int width, int height) {

    private static boolean frame(World w, BlockPos p) {
        return w.getBlockState(p).isOf(Blocks.GLOWSTONE);
    }

    public static PortalFrame find(World world, BlockPos start) {
        if (!world.getBlockState(start).isAir()) return null;
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            Direction r = Direction.from(axis, Direction.AxisDirection.POSITIVE);
            BlockPos p = start;
            int g = 0;
            while (g++ < 22 && world.getBlockState(p.down()).isAir()) p = p.down();
            if (!frame(world, p.down())) continue;
            g = 0;
            while (g++ < 22 && world.getBlockState(p.offset(r.getOpposite())).isAir()) p = p.offset(r.getOpposite());
            if (!frame(world, p.offset(r.getOpposite()))) continue;
            int w = 0;
            while (w < 22 && world.getBlockState(p.offset(r, w)).isAir()) w++;
            if (w < 2 || w >= 22 || !frame(world, p.offset(r, w))) continue;
            int h = 0;
            scan:
            while (h < 22) {
                for (int i = 0; i < w; i++) {
                    if (!world.getBlockState(p.offset(r, i).up(h)).isAir()) break scan;
                }
                h++;
            }
            if (h < 3 || h >= 22) continue;
            boolean ok = true;
            for (int i = 0; i < w && ok; i++) ok = frame(world, p.offset(r, i).down()) && frame(world, p.offset(r, i).up(h));
            for (int j = 0; j < h && ok; j++) ok = frame(world, p.offset(r, -1).up(j)) && frame(world, p.offset(r, w).up(j));
            if (ok) return new PortalFrame(p, axis, w, h);
        }
        return null;
    }

    public void fill(World world) {
        Direction r = Direction.from(axis, Direction.AxisDirection.POSITIVE);
        var state = ModBlocks.HEAVEN_PORTAL.getDefaultState().with(HeavenPortalBlock.AXIS, axis);
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                world.setBlockState(origin.offset(r, i).up(j), state, 2);
            }
        }
    }
}
