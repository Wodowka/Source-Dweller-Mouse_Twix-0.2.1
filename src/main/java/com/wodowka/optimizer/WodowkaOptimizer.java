package com.wodowka.optimizer;

import com.mojang.logging.LogUtils;
import com.wodowka.optimizer.registry.ModBlocks;
import com.wodowka.optimizer.registry.ModEntities;
import com.wodowka.optimizer.registry.ModItems;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(WodowkaOptimizer.MOD_ID)
public final class WodowkaOptimizer {
    public static final String MOD_ID = "mousetwix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WodowkaOptimizer() {
        ModBlocks.BLOCKS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModEntities.ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, WodowkaOptimizerConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MouseTwixGameplayConfig.SPEC);
        LOGGER.info("MouseTwix is loaded");
    }
}
