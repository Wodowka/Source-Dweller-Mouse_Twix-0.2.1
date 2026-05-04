package com.wodowka.optimizer.events;

import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.entity.NightDweller;
import com.wodowka.optimizer.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WodowkaOptimizer.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DwellerModEvents {
    private DwellerModEvents() {
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.NIGHT_DWELLER.get(), NightDweller.createAttributes().build());
    }
}
