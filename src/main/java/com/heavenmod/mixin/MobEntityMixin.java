package com.heavenmod.mixin;

import com.heavenmod.HeavenMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin {
    // В Раю никто не выбирает игрока целью
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void heaven$noPlayerTargets(LivingEntity target, CallbackInfo ci) {
        if (target instanceof PlayerEntity) {
            MobEntity self = (MobEntity) (Object) this;
            if (self.getWorld().getRegistryKey() == HeavenMod.HEAVEN_WORLD) ci.cancel();
        }
    }
}
