package com.untileternity2.mixin.focus;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityFocusDataAccessor {
    @Accessor(value = "persistentData", remap = false)
    CompoundTag untileternity2$getExistingForgeData();
}
