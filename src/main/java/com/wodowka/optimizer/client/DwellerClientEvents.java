package com.wodowka.optimizer.client;

import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.client.model.NightDwellerModel;
import com.wodowka.optimizer.client.renderer.NightDwellerRenderer;
import com.wodowka.optimizer.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WodowkaOptimizer.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DwellerClientEvents {
    private DwellerClientEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NIGHT_DWELLER.get(), NightDwellerRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NightDwellerModel.LAYER_LOCATION, NightDwellerModel::createBodyLayer);
    }
}
