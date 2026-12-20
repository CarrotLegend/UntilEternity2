package com.untileternity2.mixin;

import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.common.data.CuriosSlotManager;

@Mixin(CuriosSlotManager.class)
public interface CuriosSlotManagerAccessor {
    @Accessor(value = "slots", remap = false)
    void untileternity2$setSlots(Map<String, ISlotType> slots);
}
