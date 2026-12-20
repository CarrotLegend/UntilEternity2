package com.untileternity2.mixin;

import com.google.gson.JsonElement;
import com.untileternity2.compat.curios.CuriosRingFallback;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.common.data.CuriosEntityManager;

@Mixin(CuriosEntityManager.class)
public class CuriosEntityManagerMixin {
    @Shadow(remap = false)
    private Map<EntityType<?>, Map<String, ISlotType>> entitySlots;

    @Inject(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("RETURN"),
            require = 1,
            allow = 1,
            remap = false
    )
    private void untileternity2$provideFallback(Map<ResourceLocation, JsonElement> definitions,
                                                ResourceManager resources, ProfilerFiller profiler,
                                                CallbackInfo callback) {
        entitySlots = CuriosRingFallback.addIfMissing(entitySlots, resources);
    }
}
