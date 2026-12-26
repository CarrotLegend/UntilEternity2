package com.untileternity2.registry;

import com.untileternity2.UntilEternity2;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, UntilEternity2.MOD_ID);

    public static final RegistryObject<Attribute> ALL_DAMAGE = registerMultiplier("all_damage");
    public static final RegistryObject<Attribute> FOCUS_DAMAGE = registerMultiplier("focus_damage");

    private ModAttributes() {
    }

    public static void register(IEventBus bus) {
        ATTRIBUTES.register(bus);
        bus.addListener(ModAttributes::addPlayerAttributes);
    }

    private static RegistryObject<Attribute> registerMultiplier(String name) {
        return ATTRIBUTES.register(name, () -> new RangedAttribute(
                "attribute.name." + UntilEternity2.MOD_ID + "." + name, 1.0, 0.0, 32767.0).setSyncable(true));
    }

    private static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ALL_DAMAGE.get());
        event.add(EntityType.PLAYER, FOCUS_DAMAGE.get());
    }
}
