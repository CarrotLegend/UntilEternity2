package com.untileternity2.compat.goety;

import com.untileternity2.UntilEternity2;
import com.untileternity2.mixin.focus.EntityFocusDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID)
public final class FocusCast {
    private static final String CASTER_KEY = UntilEternity2.MOD_ID + ":focus_caster";
    private static final ThreadLocal<UUID> ACTIVE_CASTER = new ThreadLocal<>();

    private FocusCast() {
    }

    public static void run(UUID caster, Runnable action) {
        UUID previous = ACTIVE_CASTER.get();
        ACTIVE_CASTER.set(caster);
        try {
            action.run();
        } finally {
            if (previous == null) {
                ACTIVE_CASTER.remove();
            } else {
                ACTIVE_CASTER.set(previous);
            }
        }
    }

    public static UUID entityCaster(Entity entity) {
        if (entity == null || entity instanceof LivingEntity) {
            return null;
        }
        CompoundTag data = ((EntityFocusDataAccessor) entity).untileternity2$getExistingForgeData();
        return data != null && data.hasUUID(CASTER_KEY) ? data.getUUID(CASTER_KEY) : null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void markCastEntity(EntityJoinLevelEvent event) {
        UUID caster = ACTIVE_CASTER.get();
        if (caster == null || event.getLevel().isClientSide() || event.loadedFromDisk()
                || event.getEntity() instanceof LivingEntity || entityCaster(event.getEntity()) != null) {
            return;
        }
        event.getEntity().getPersistentData().putUUID(CASTER_KEY, caster);
    }

    public static ServerPlayer findCaster(ServerLevel level, DamageSource source) {
        Entity direct = source.getDirectEntity();
        Entity causing = source.getEntity();
        UUID marked = entityCaster(direct);
        if (marked == null) {
            marked = entityCaster(causing);
        }
        if (marked != null) {
            return level.getServer().getPlayerList().getPlayer(marked);
        }

        UUID active = ACTIVE_CASTER.get();
        if (active == null) {
            return null;
        }
        ServerPlayer caster = level.getServer().getPlayerList().getPlayer(active);
        if (caster == null || (direct instanceof LivingEntity && direct != caster)
                || (causing instanceof LivingEntity && causing != caster)) {
            return null;
        }
        if (direct == caster || causing == caster || GoetyDamageOwnership.getOwner(source) == caster) {
            return caster;
        }
        return null;
    }
}
