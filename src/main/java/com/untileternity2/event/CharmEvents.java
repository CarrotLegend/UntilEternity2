package com.untileternity2.event;

import com.untileternity2.UntilEternity2;
import com.untileternity2.data.CharmAbsorption;
import com.untileternity2.item.curio.CharmRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID)
public class CharmEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void limitHealing(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        CharmRules rule = CharmRules.equipped(player);
        if (rule == CharmRules.NONE) {
            return;
        }

        float remaining = rule.healthLimit(player) - player.getHealth();
        if (remaining <= 0.0F) {
            event.setCanceled(true);
        } else if (event.getAmount() > remaining) {
            event.setAmount(remaining);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void boostDamage(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide || !Float.isFinite(event.getAmount()) || event.getAmount() <= 0.0F) {
            return;
        }

        ServerPlayer player = attacker(event.getSource());
        if (player != null && player.isAlive()) {
            float multiplier = CharmRules.equipped(player).damageMultiplier();
            if (multiplier > 1.0F) {
                event.setAmount((float) Math.min(Float.MAX_VALUE, (double) event.getAmount() * multiplier));
            }
        }
    }

    public static float limitDirectHealthWrite(ServerPlayer player, float requested) {
        if (requested <= player.getHealth() || player.isDeadOrDying()) {
            return requested;
        }

        CharmRules rule = CharmRules.equipped(player);
        if (rule == CharmRules.NONE) {
            return requested;
        }
        return Math.min(requested, rule.healthLimit(player));
    }

    public static void applyDamageHealth(LivingEntity target, float requested, DamageSource source) {
        float before = target.getHealth();
        if (target instanceof ServerPlayer player) {
            CharmRules rule = CharmRules.equipped(player);
            if (rule != CharmRules.NONE) {
                float limit = rule.healthLimit(player);
                if (before > limit) {
                    requested = limit - Math.max(0.0F, before - requested);
                    before = limit;
                }
            }
        }

        target.setHealth(requested);

        float damage = before - target.getHealth();
        if (target.level().isClientSide || !Float.isFinite(damage) || damage <= 0.0F) {
            return;
        }

        ServerPlayer player = attacker(source);
        if (player != null && player != target && player.isAlive()
                && CharmRules.equipped(player) == CharmRules.SELF_DESTROYER) {
            CharmAbsorption.gain(player, damage);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            CharmRules.enforce(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CharmAbsorption.validateSavedBalance(player);
            CharmRules.enforce(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath() && event.getOriginal() instanceof ServerPlayer original
                && event.getEntity() instanceof ServerPlayer replacement) {
            CharmAbsorption.copyBalance(original, replacement);
        }
    }

    private static ServerPlayer attacker(DamageSource source) {
        Entity causing = source.getEntity();
        Entity direct = source.getDirectEntity();
        if (causing instanceof ServerPlayer player) {
            if (direct instanceof LivingEntity && direct != player) {
                return null;
            }
            return player;
        }

        if (causing != null && causing != direct) {
            return null;
        }

        if (direct instanceof Projectile projectile && projectile.getOwner() instanceof ServerPlayer player) {
            return player;
        }
        if (direct instanceof AreaEffectCloud cloud && cloud.getOwner() instanceof ServerPlayer player) {
            return player;
        }
        if (direct instanceof PrimedTnt tnt && tnt.getOwner() instanceof ServerPlayer player) {
            return player;
        }
        return null;
    }
}
