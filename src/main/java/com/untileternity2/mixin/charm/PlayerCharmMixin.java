package com.untileternity2.mixin.charm;

import com.untileternity2.data.CharmAbsorption;
import com.untileternity2.data.CharmAbsorptionAccess;
import com.untileternity2.event.CharmEvents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Player.class)
public abstract class PlayerCharmMixin implements CharmAbsorptionAccess {
    @Shadow
    @Final
    private static EntityDataAccessor<Float> DATA_PLAYER_ABSORPTION_ID;

    @Override
    public void untileternity2$setAbsorptionTotal(float amount) {
        Player player = (Player) (Object) this;
        player.getEntityData().set(DATA_PLAYER_ABSORPTION_ID, amount);
    }

    @ModifyVariable(method = "setAbsorptionAmount(F)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1, allow = 1)
    private float untileternity2$keepCharmBalance(float amount) {
        if ((Object) this instanceof ServerPlayer player) {
            return CharmAbsorption.protectOwnedBalance(player, amount);
        }
        return amount;
    }

    @Redirect(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setAbsorptionAmount(F)V"),
            require = 1, allow = 1)
    private void untileternity2$consumeCharmFirst(Player target, float remaining) {
        if (target instanceof ServerPlayer player) {
            CharmAbsorption.consumeFromTotal(player, remaining);
        } else {
            target.setAbsorptionAmount(remaining);
        }
    }

    @Redirect(method = "actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"),
            require = 1, allow = 1)
    private void untileternity2$measureDamage(Player target, float health, DamageSource source, float amount) {
        CharmEvents.applyDamageHealth(target, health, source);
    }
}
