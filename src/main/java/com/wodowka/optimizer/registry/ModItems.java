package com.wodowka.optimizer.registry;

import com.wodowka.optimizer.WodowkaOptimizer;
import com.wodowka.optimizer.item.MouseTwixToothItem;
import com.wodowka.optimizer.item.TabletsItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WodowkaOptimizer.MOD_ID);

    public static final RegistryObject<Item> TABLETS = ITEMS.register(
            "tablets",
            () -> new TabletsItem(new Item.Properties().stacksTo(1).tab(CreativeModeTab.TAB_BREWING))
    );

    public static final RegistryObject<Item> LAIR_PORTAL = ITEMS.register(
            "lair_portal",
            () -> new BlockItem(ModBlocks.LAIR_PORTAL.get(), new Item.Properties().tab(CreativeModeTab.TAB_MISC))
    );

    public static final RegistryObject<Item> MOUSETWIX_TOOTH = ITEMS.register(
            "mousetwix_tooth",
            () -> new MouseTwixToothItem(new Item.Properties().stacksTo(1).tab(CreativeModeTab.TAB_MISC))
    );

    private ModItems() {
    }
}
