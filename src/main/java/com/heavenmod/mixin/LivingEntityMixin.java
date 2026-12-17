package com.heavenmod.mixin;

import com.heavenmod.HeavenMod;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    // Страховка: мобы в Раю не могут нанести урон игроку (слаймы, взрывы и т.п.)
    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void heaven$friendly(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof PlayerEntity && source.getAttacker() instanceof MobEntity
                && self.getWorld().getRegistryKey() == HeavenMod.HEAVEN_WORLD) {
            cir.setReturnValue(false);
        }
    }
}
