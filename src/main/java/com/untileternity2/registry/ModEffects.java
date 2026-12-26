package com.untileternity2.registry;

import com.untileternity2.UntilEternity2;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, UntilEternity2.MOD_ID);

    public static final RegistryObject<MobEffect> AMBER_SHIELD = EFFECTS.register("amber_shield",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xE99538) {});

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
    }
}
