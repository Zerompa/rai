package com.heavenmod.world;

import net.minecraft.block.BlockState;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.FlyingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.Flutterer;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Заставляет обычных наземных мобов парить над облаками. */
public class AngelHover {
    public static void tick(ServerWorld world, MobEntity m) {
        if (m instanceof Flutterer || m instanceof FlyingEntity || m instanceof BatEntity || m instanceof BlazeEntity
                || m instanceof VexEntity || m instanceof WaterCreatureEntity || m instanceof EnderDragonEntity
                || m.hasVehicle()) return;

        m.setNoGravity(true);
        m.fallDistance = 0;

        double ground = groundDistance(world, m);
        if (ground < 0) return; // над бездной: просто висим
        double target = 1.8 + 0.7 * Math.sin((m.age + m.getId() * 13) * 0.06);
        Vec3d v = m.getVelocity();
        double vy = v.y * 0.8 + MathHelper.clamp((target - ground) * 0.04, -0.05, 0.05);
        m.setVelocity(v.x, vy, v.z);
        m.setOnGround(true); // чтобы в воздухе они ходили с нормальной скоростью
    }

    private static double groundDistance(ServerWorld world, MobEntity m) {
        BlockPos base = m.getBlockPos();
        for (int i = 0; i <= 8; i++) {
            BlockPos p = base.down(i);
            BlockState s = world.getBlockState(p);
            if (!s.getCollisionShape(world, p).isEmpty()) {
                return m.getY() - (p.getY() + 1);
            }
        }
        return -1;
    }
}
