package com.untileternity2.data;

import com.untileternity2.UntilEternity2;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public class CharmAbsorption {
    private static final String OWNED_KEY = UntilEternity2.MOD_ID + ":charm_absorption";
    private static final float MAX_OWNED = 2000.0F;
    private static final float DAMAGE_CONVERSION = 0.5F;

    public static float owned(ServerPlayer player) {
        float saved = sanitize(player.getPersistentData().getFloat(OWNED_KEY));
        return Math.min(Math.min(saved, MAX_OWNED), sanitize(player.getAbsorptionAmount()));
    }

    public static float ordinary(LivingEntity entity) {
        if (entity instanceof ServerPlayer player) {
            return Math.max(0.0F, player.getAbsorptionAmount() - owned(player));
        }
        return entity.getAbsorptionAmount();
    }

    public static void gain(ServerPlayer player, float damage) {
        if (!Float.isFinite(damage) || damage <= 0.0F) {
            return;
        }

        float current = owned(player);
        float updated = Math.min(MAX_OWNED, current + damage * DAMAGE_CONVERSION);
        if (updated > current) {
            write(player, ordinary(player), updated);
        }
    }

    public static void clear(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(OWNED_KEY)) {
            return;
        }

        float ordinary = ordinary(player);
        setRecorded(player, 0.0F);
        setTotal(player, ordinary);
    }

    public static void validateSavedBalance(ServerPlayer player) {
        setRecorded(player, owned(player));
    }

    public static void copyBalance(ServerPlayer original, ServerPlayer replacement) {
        float balance = owned(original);
        if (balance > 0.0F) {
            write(replacement, ordinary(replacement), balance);
        }
    }

    public static void consumeFromTotal(ServerPlayer player, float remaining) {
        float total = sanitize(player.getAbsorptionAmount());
        float updatedTotal = sanitize(remaining);
        float consumed = Math.max(0.0F, total - updatedTotal);
        setRecorded(player, Math.max(0.0F, owned(player) - consumed));
        setTotal(player, updatedTotal);
    }

    public static void setTotal(ServerPlayer player, float amount) {
        ((CharmAbsorptionAccess) player).untileternity2$setAbsorptionTotal(sanitize(amount));
    }

    public static float protectOwnedBalance(ServerPlayer player, float externalTotal) {
        return Math.max(sanitize(externalTotal), owned(player));
    }

    public static void setOrdinary(LivingEntity entity, float amount) {
        if (entity instanceof ServerPlayer player) {
            setTotal(player, sanitize(amount) + owned(player));
        } else {
            entity.setAbsorptionAmount(amount);
        }
    }

    private static void write(ServerPlayer player, float ordinary, float charm) {
        setRecorded(player, charm);
        setTotal(player, ordinary + charm);
    }

    private static void setRecorded(ServerPlayer player, float balance) {
        CompoundTag data = player.getPersistentData();
        if (balance > 0.0F) {
            data.putFloat(OWNED_KEY, balance);
        } else {
            data.remove(OWNED_KEY);
        }
    }

    private static float sanitize(float amount) {
        if (!Float.isFinite(amount) || amount <= 0.0F) {
            return 0.0F;
        }
        return amount;
    }
}
