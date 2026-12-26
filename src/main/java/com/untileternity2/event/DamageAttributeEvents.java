package com.untileternity2.event;

import com.untileternity2.UntilEternity2;
import com.untileternity2.compat.goety.FocusCast;
import com.untileternity2.compat.goety.GoetyDamageOwnership;
import com.untileternity2.registry.ModAttributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID)
public final class DamageAttributeEvents {
    private DamageAttributeEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void applyDamageMultipliers(LivingHurtEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || !Float.isFinite(event.getAmount()) || event.getAmount() <= 0.0F) {
            return;
        }

        DamageSource source = event.getSource();
        ServerPlayer attacker = findAttacker(source);
        ServerPlayer caster = FocusCast.findCaster(level, source);
        double multiplier = 1.0;
        if (attacker != null && attacker != event.getEntity()) {
            multiplier = attacker.getAttributeValue(ModAttributes.ALL_DAMAGE.get());
        }
        if (caster != null) {
            double focus = caster.getAttributeValue(ModAttributes.FOCUS_DAMAGE.get());
            if (focus > 0.0) {
                multiplier *= focus;
            }
        }
        if (multiplier != 1.0 && Double.isFinite(multiplier)) {
            event.setAmount((float) Math.min(Float.MAX_VALUE, event.getAmount() * multiplier));
        }
    }

    private static ServerPlayer findAttacker(DamageSource source) {
        ServerPlayer player = followOwners(source.getEntity());
        if (player == null) {
            player = followOwners(GoetyDamageOwnership.getOwner(source));
        }
        if (player == null) {
            player = followOwners(source.getDirectEntity());
        }
        return player;
    }

    private static ServerPlayer followOwners(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            return player;
        }
        if (!(entity instanceof Projectile) && !(entity instanceof OwnableEntity)) {
            return null;
        }
        Set<Entity> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        return followOwners(entity, 8, visited);
    }

    private static ServerPlayer followOwners(Entity entity, int remaining, Set<Entity> visited) {
        if (entity == null || !visited.add(entity)) {
            return null;
        }
        try {
            if (entity instanceof ServerPlayer player) {
                return player;
            }
            if (remaining == 0) {
                return null;
            }
            if (entity instanceof Projectile projectile) {
                ServerPlayer owner = followOwners(projectile.getOwner(), remaining - 1, visited);
                if (owner != null) {
                    return owner;
                }
            }
            if (entity instanceof OwnableEntity ownable) {
                return followOwners(ownable.getOwner(), remaining - 1, visited);
            }
            return null;
        } finally {
            visited.remove(entity);
        }
    }
}
