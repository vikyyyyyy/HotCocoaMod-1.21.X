// java
package com.example.examplemod.item;

import com.example.examplemod.ExampleMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import static net.minecraft.world.level.block.Blocks.CAULDRON;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ExampleMod.MODID);

    public static final RegistryObject<Block> TIERED_LAVA_CAULDRON =
            BLOCKS.register("tiered_lava_cauldron",
                    () -> new TieredLavaCauldronBlock(BlockBehaviour.Properties.ofFullCopy(CAULDRON).requiresCorrectToolForDrops().strength(2.0F).lightLevel((state) -> {
                        int level = state.getValue(BlockStateProperties.LEVEL_CAULDRON);
                        return level * 4; // 熔岩等级越高，光照越强
                    })));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}