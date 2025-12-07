package com.example.examplemod.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LavaCauldronBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class TieredLavaCauldronBlock extends LavaCauldronBlock {
    //public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 3); // 定义一个表示熔岩等级的属性，范围从0到3
    public static final MapCodec<TieredLavaCauldronBlock> CODEC = simpleCodec(TieredLavaCauldronBlock::new); // 用于序列化和反序列化
    private static final double FULL_HEIGHT = 0.9375D;

    public TieredLavaCauldronBlock(BlockBehaviour.Properties properties) {
        super(properties); // 使用熔岩交互
        // 使用官方的 LEVEL_CAULDRON 属性并设置默认值为1
        this.registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.LEVEL_CAULDRON, 1));

    }

//    @Override
//    public MapCodec<TieredLavaCauldronBlock> codec() {
//        return CODEC;
//    }
    @Override
    protected double getContentHeight(BlockState state) {
        int level = Math.max(0, state.getValue(BlockStateProperties.LEVEL_CAULDRON)); // 获取当前熔岩等级，确保不小于0
        return (level / 3.0D) * FULL_HEIGHT; // 根据熔岩等级计算内容物高度
    }
    @Override
    public boolean isFull(BlockState state) {
        return state.getValue(BlockStateProperties.LEVEL_CAULDRON) >= 3; // 当熔岩等级为3时，认为是满的
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (this.isEntityInsideContent(state, pos, entity)) {
            entity.lavaHurt(); // 对在熔岩中的实体造成伤害
        }
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.LEVEL_CAULDRON); // 明确添加 LEVEL 属性
    }
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return state.getValue(BlockStateProperties.LEVEL_CAULDRON); // 返回熔岩等级作为红石信号强度
    }
    /**
     * 增加一格岩浆：若增加后达到 3 则替换为原版 `Blocks.LAVA_CAULDRON`（无 LEVEL 属性的满格岩浆锅）；
     * 否则直接把 blockstate 的 LEVEL +1 写回世界。
     *
     * 在服务器端调用；调用方应先检查方块确实是该类实例或具有 LEVEL 属性。
     */
    public static void addOne(Level world, BlockPos pos, BlockState state) {
        if (world.isClientSide) return;
        if (!state.hasProperty(BlockStateProperties.LEVEL_CAULDRON)) {
            // 保险：若没有 LEVEL，直接替换为完整 lava cauldron
            world.setBlock(pos, Blocks.LAVA_CAULDRON.defaultBlockState(), 3);
            return;
        }
        int cur = state.getValue(BlockStateProperties.LEVEL_CAULDRON);
        int next = cur + 1;
        if (next >= 3) {
            // 变为真·满格岩浆炼药锅（使用原版方块，保留其所有行为）
            world.setBlock(pos, Blocks.LAVA_CAULDRON.defaultBlockState(), 3);
        } else {
            world.setBlock(pos, state.setValue(BlockStateProperties.LEVEL_CAULDRON, next), 3);
        }
    }
    @Override
    protected void tick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom) {
        BlockPos blockpos = PointedDripstoneBlock.findStalactiteTipAboveCauldron(pLevel, pPos);
        if (blockpos != null) {
            Fluid fluid = PointedDripstoneBlock.getCauldronFillFluidType(pLevel, blockpos);
            if (fluid != Fluids.EMPTY && this.canReceiveStalactiteDrip(fluid)) {
                this.receiveStalactiteDrip(pState, pLevel, pPos, fluid);
            }
        }
    }
    protected boolean canReceiveStalactiteDrip(Fluid pFluid) {
        return pFluid == Fluids.LAVA;
    }
    protected void receiveStalactiteDrip(BlockState pState, Level pLevel, BlockPos pPos, Fluid pFluid) {
        if (pLevel.isClientSide) return;
        if (pFluid != Fluids.LAVA) return;
        if (isFull(pState)) return;

        // 复用 addOne（会在达到满格时替换为原版 LAVA_CAULDRON）
        addOne(pLevel, pPos, pState);

        BlockState newState = pLevel.getBlockState(pPos);
        pLevel.gameEvent(GameEvent.BLOCK_CHANGE, pPos, GameEvent.Context.of(newState));
        pLevel.levelEvent(1047, pPos, 0); // 熔岩滴落声音
    }
}
