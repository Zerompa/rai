package com.heavenmod.world;

import com.heavenmod.HeavenMod;
import com.heavenmod.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PortalHandler {
    private static final Map<UUID, int[]> DATA = new HashMap<>(); // [последний тик, счётчик, кулдаун до]

    public static void touch(ServerPlayerEntity p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        int now = server.getTicks();
        int[] d = DATA.computeIfAbsent(p.getUuid(), k -> new int[]{-100, 0, 0});
        if (now < d[2]) { d[0] = now; return; }
        if (now - d[0] > 3) d[1] = 0;
        d[0] = now;
        d[1]++;
        int need = p.isCreative() ? 1 : 60;
        if (d[1] >= need) {
            d[1] = 0;
            d[2] = now + 120;
            if (p.getWorld().getRegistryKey() == HeavenMod.HEAVEN_WORLD) sendToOverworld(p);
            else sendToHeaven(p);
        }
    }

    public static void sendToHeaven(ServerPlayerEntity p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        ServerWorld heaven = server.getWorld(HeavenMod.HEAVEN_WORLD);
        if (heaven == null) {
            p.sendMessage(Text.literal("Измерение Рая не загружено."), true);
            return;
        }
        int cx = Math.floorDiv(p.getBlockX(), 32) * 32 + 16;
        int cz = Math.floorDiv(p.getBlockZ(), 32) * 32 + 16;
        buildArrival(heaven, cx, cz);
        p.teleport(heaven, cx + 1.0, 91, cz + 3.0, 180f, 0f);
        p.fallDistance = 0;
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 400, 0));
    }

    public static void sendToOverworld(ServerPlayerEntity p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        ServerWorld ow = server.getOverworld();
        int x = p.getBlockX(), z = p.getBlockZ();
        int y = Math.max(ow.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z), ow.getBottomY() + 1);
        p.teleport(ow, x + 0.5, y, z + 0.5, p.getYaw(), 0f);
        p.fallDistance = 0;
    }

    /** Платформа с готовым порталом, чтобы всегда можно было вернуться. */
    private static void buildArrival(ServerWorld w, int cx, int cz) {
        if (w.getBlockState(new BlockPos(cx, 92, cz)).isOf(ModBlocks.HEAVEN_PORTAL)) return;
        BlockState stone = ModBlocks.CLOUD_STONE.getDefaultState();
        BlockState bricks = ModBlocks.MARBLE_BRICKS.getDefaultState();
        BlockPos.Mutable m = new BlockPos.Mutable();
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                for (int y = 91; y <= 98; y++) w.setBlockState(m.set(cx + x, y, cz + z), Blocks.AIR.getDefaultState(), 2);
                boolean edge = Math.abs(x) == 5 || Math.abs(z) == 5;
                w.setBlockState(m.set(cx + x, 90, cz + z), edge ? bricks : stone, 2);
                w.setBlockState(m.set(cx + x, 89, cz + z), stone, 2);
                if (Math.abs(x) <= 3 && Math.abs(z) <= 3) w.setBlockState(m.set(cx + x, 88, cz + z), stone, 2);
            }
        }
        BlockState glow = Blocks.GLOWSTONE.getDefaultState();
        BlockState portal = ModBlocks.HEAVEN_PORTAL.getDefaultState().with(HeavenPortalBlock.AXIS, net.minecraft.util.math.Direction.Axis.X);
        for (int x = cx - 1; x <= cx + 2; x++) {
            for (int y = 90; y <= 94; y++) {
                boolean border = x == cx - 1 || x == cx + 2 || y == 90 || y == 94;
                w.setBlockState(m.set(x, y, cz), border ? glow : portal, 2);
            }
        }
    }
}
