package com.untileternity2.mixin.charm;

import com.untileternity2.data.CharmAbsorption;
import net.minecraft.world.effect.AbsoptionMobEffect;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbsoptionMobEffect.class)
public abstract class AbsorptionEffectMixin {
    @Redirect(method = {
            "addAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V",
            "removeAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getAbsorptionAmount()F"),
            require = 2, allow = 2)
    private float untileternity2$readOrdinaryAbsorption(LivingEntity entity) {
        return CharmAbsorption.ordinary(entity);
    }

    @Redirect(method = {
            "addAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V",
            "removeAttributeModifiers(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/attributes/AttributeMap;I)V"
    }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V"),
            require = 2, allow = 2)
    private void untileternity2$writeOrdinaryAbsorption(LivingEntity entity, float amount) {
        CharmAbsorption.setOrdinary(entity, amount);
    }
}
