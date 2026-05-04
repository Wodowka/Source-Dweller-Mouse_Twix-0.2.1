package com.wodowka.optimizer.registry;

import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.entity.NightDweller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WodowkaOptimizer.MOD_ID);

    public static final RegistryObject<EntityType<NightDweller>> NIGHT_DWELLER = ENTITIES.register(
            "night_dweller",
            () -> EntityType.Builder.of(NightDweller::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.85F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(WodowkaOptimizer.MOD_ID + ":night_dweller")
    );

    private ModEntities() {
    }
}
