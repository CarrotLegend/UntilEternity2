package com.untileternity2;

import com.untileternity2.registry.InfusionRegistration;
import com.untileternity2.registry.ModAttributes;
import com.untileternity2.registry.ModItems;
import com.untileternity2.registry.ShapingRegistration;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(UntilEternity2.MOD_ID)
public class UntilEternity2 {
    public static final String MOD_ID = "untileternity2";

    public UntilEternity2() {
        ShapingRegistration.register(FMLJavaModLoadingContext.get().getModEventBus());
        InfusionRegistration.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModItems.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModAttributes.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
