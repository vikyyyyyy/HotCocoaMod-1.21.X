package com.example.examplemod.item;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;



public class ModItems {
    public static final DeferredRegister<Item> ITEMS = 
        DeferredRegister.create(ForgeRegistries.ITEMS, ExampleMod.MODID); //延迟注册器

    public static final RegistryObject<Item> HOT_COCOA = 
        ITEMS.register("hot_cocoa", 
        () -> new HotCocoaItem(new Item.Properties().food(new FoodProperties.Builder().alwaysEdible()
        .nutrition(2).saturationModifier(2f)
        .build())));
    public static final RegistryObject<Item> MUG_MOLD =
        ITEMS.register("mug_mold", () -> new MugMoldItem(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> MUG = 
        ITEMS.register("mug", () -> new MugItem(new Item.Properties().stacksTo(64)));

    // 盛满后的三种状态（简单 Item，按需可改为自定义类）
    public static final RegistryObject<Item> MUG_WATER =
        ITEMS.register("mug_water", 
        () -> new MugWaterItem(new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().alwaysEdible()
        .build())));
    public static final RegistryObject<Item> TIERED_LAVA_CAULDRON =
            ITEMS.register("tiered_lava_cauldron",
                    () -> new BlockItem(ModBlocks.TIERED_LAVA_CAULDRON.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MUG_LAVA =
        ITEMS.register("mug_lava", 
        () -> new MugLavaItem(new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().alwaysEdible()
        .build())));

    public static final RegistryObject<Item> MUG_MILK =
        ITEMS.register("mug_milk", 
        () -> new MugMilkItem(new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().alwaysEdible()
        .nutrition(2).saturationModifier(2f)
        .build())));


    public static void register(IEventBus eventBus) { //注册事件
        ITEMS.register(eventBus);
        
    }

    
}
