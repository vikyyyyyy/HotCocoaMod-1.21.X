package com.example.examplemod.item;

import com.example.examplemod.ExampleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.network.chat.Component;
import net.minecraftforge.eventbus.api.IEventBus;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = 
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExampleMod.MODID); //延迟注册器
    public static final RegistryObject<CreativeModeTab> EXAMPLE_TAB = 
        CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.literal("Example Mod Tab"))
            .icon(() -> new ItemStack(ModItems.HOT_COCOA.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.HOT_COCOA.get());
                output.accept(ModItems.MUG_WATER.get());
                output.accept(ModItems.MUG_LAVA.get());
                output.accept(ModItems.MUG_MILK.get());
                output.accept(ModItems.MUG.get());
                output.accept(ModItems.MUG_MOLD.get());
            })
            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
