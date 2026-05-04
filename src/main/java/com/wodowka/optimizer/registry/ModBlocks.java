package com.wodowka.optimizer.registry;

import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.block.LairPortalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, WodowkaOptimizer.MOD_ID);

    public static final RegistryObject<Block> LAIR_PORTAL = BLOCKS.register(
            "lair_portal",
            () -> new LairPortalBlock(BlockBehaviour.Properties.of(Material.PORTAL)
                    .noCollission()
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(state -> 9))
    );

    private ModBlocks() {
    }
}
