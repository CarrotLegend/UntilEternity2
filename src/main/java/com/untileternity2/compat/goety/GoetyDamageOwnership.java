package com.untileternity2.compat.goety;

import com.Polarice3.Goety.utils.OwnedDamageSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

public final class GoetyDamageOwnership {
    private GoetyDamageOwnership() {
    }

    public static Entity getOwner(DamageSource source) {
        if (source instanceof OwnedDamageSource owned) {
            return owned.getOwner();
        }
        return null;
    }
}
