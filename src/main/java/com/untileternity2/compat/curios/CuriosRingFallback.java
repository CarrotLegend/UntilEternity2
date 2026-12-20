package com.untileternity2.compat.curios;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.untileternity2.UntilEternity2;
import com.untileternity2.mixin.CuriosSlotManagerAccessor;
import java.io.IOException;
import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.type.ISlotType;
import top.theillusivec4.curios.common.data.CuriosSlotManager;
import top.theillusivec4.curios.common.slottype.SlotType;

public class CuriosRingFallback {
    private static final String RING = CuriosRingEvents.RING;
    private static final ResourceLocation CURIOS_TEMPLATE = new ResourceLocation("curios", "curios/slots/ring.json");
    private static final ResourceLocation FALLBACK = new ResourceLocation(UntilEternity2.MOD_ID, "curios/slots/_ring.json");

    public static Map<EntityType<?>, Map<String, ISlotType>> addIfMissing(
            Map<EntityType<?>, Map<String, ISlotType>> entitySlots, ResourceManager resources) {
        Map<String, ISlotType> playerSlots = entitySlots.getOrDefault(EntityType.PLAYER, Map.of());
        if (playerSlots.containsKey(RING)) {
            return entitySlots;
        }

        CuriosSlotManager manager = CuriosSlotManager.SERVER;
        ISlotType ring = manager.getSlots().get(RING);
        if (ring == null || isUnassignedTemplate(entitySlots, resources, manager)) {
            ring = loadFallback(resources);
            Map<String, ISlotType> globalSlots = new LinkedHashMap<>(manager.getSlots());
            globalSlots.put(RING, ring);
            ((CuriosSlotManagerAccessor) manager).untileternity2$setSlots(Map.copyOf(globalSlots));
        }

        Map<String, ISlotType> updatedPlayerSlots = new LinkedHashMap<>(playerSlots);
        updatedPlayerSlots.put(RING, ring);
        Map<EntityType<?>, Map<String, ISlotType>> updatedEntitySlots = new LinkedHashMap<>(entitySlots);
        updatedEntitySlots.put(EntityType.PLAYER, Map.copyOf(updatedPlayerSlots));
        return Map.copyOf(updatedEntitySlots);
    }

    private static boolean isUnassignedTemplate(Map<EntityType<?>, Map<String, ISlotType>> entitySlots,
                                                ResourceManager resources, CuriosSlotManager manager) {
        if (!manager.getModsFromSlots().getOrDefault(RING, Set.of()).equals(Set.of("curios"))
                || entitySlots.values().stream().anyMatch(slots -> slots.containsKey(RING))) {
            return false;
        }

        Resource active = resources.getResource(CURIOS_TEMPLATE).orElse(null);
        if (active == null) {
            return false;
        }

        var curiosFile = ModList.get().getModFileById("curios").getFile();
        var packagedTemplate = curiosFile.findResource("data", "curios", "curios", "slots", "ring.json");
        try (Reader activeReader = active.openAsReader();
             Reader packagedReader = java.nio.file.Files.newBufferedReader(packagedTemplate)) {
            return JsonParser.parseReader(activeReader).equals(JsonParser.parseReader(packagedReader));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the Curios ring slot template", exception);
        }
    }

    private static ISlotType loadFallback(ResourceManager resources) {
        try (Reader reader = resources.getResourceOrThrow(FALLBACK).openAsReader()) {
            JsonObject data = JsonParser.parseReader(reader).getAsJsonObject();
            SlotType.Builder builder = new SlotType.Builder(RING);
            CuriosSlotManager.fromJson(builder, data);
            return builder.build();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the UntilEternity2 ring slot fallback", exception);
        }
    }
}
