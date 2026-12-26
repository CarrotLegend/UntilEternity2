package com.untileternity2.mixin.focus;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.untileternity2.compat.goety.FocusCast;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.UUID;

@Mixin(ServerLevel.class)
public abstract class ServerLevelFocusCastMixin {
    @WrapOperation(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"), require = 1, allow = 1)
    private void untileternity2$tickCastEntity(Entity entity, Operation<Void> original) {
        UUID caster = FocusCast.entityCaster(entity);
        if (caster == null) {
            original.call(entity);
            return;
        }
        FocusCast.run(caster, () -> original.call(entity));
    }
}
