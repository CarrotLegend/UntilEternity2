package com.untileternity2.mixin.charm;

import com.untileternity2.data.CharmAbsorption;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.attributeslib.impl.AttributeEvents", remap = false)
public abstract class ApothicOverhealMixin {
    @Redirect(method = "lifeStealOverheal(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getAbsorptionAmount()F", remap = true),
            require = 2, allow = 2)
    private float untileternity2$readOrdinaryAbsorption(LivingEntity entity) {
        return CharmAbsorption.ordinary(entity);
    }

    @Redirect(method = "lifeStealOverheal(Lnet/minecraftforge/event/entity/living/LivingHurtEvent;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setAbsorptionAmount(F)V", remap = true),
            require = 1, allow = 1)
    private void untileternity2$writeOrdinaryAbsorption(LivingEntity entity, float amount) {
        CharmAbsorption.setOrdinary(entity, amount);
    }
}
