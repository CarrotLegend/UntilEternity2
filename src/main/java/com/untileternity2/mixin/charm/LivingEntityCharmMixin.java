package com.untileternity2.mixin.charm;

import com.untileternity2.data.CharmAbsorption;
import com.untileternity2.event.CharmEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityCharmMixin {
    @ModifyVariable(method = "setHealth(F)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1, allow = 1)
    private float untileternity2$capDirectHealing(float health) {
        if ((Object) this instanceof ServerPlayer player) {
            return CharmEvents.limitDirectHealthWrite(player, health);
        }
        return health;
    }

    @Redirect(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V"),
            require = 1, allow = 1)
    private void untileternity2$measureDamage(LivingEntity target, float health, DamageSource source, float amount) {
        CharmEvents.applyDamageHealth(target, health, source);
    }

    @Redirect(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V"),
            require = 1, allow = 1)
    private void untileternity2$restoreSavedTotal(LivingEntity entity, float total) {
        if (entity instanceof ServerPlayer player) {
            CharmAbsorption.setTotal(player, total);
        } else {
            entity.setAbsorptionAmount(total);
        }
    }
}
