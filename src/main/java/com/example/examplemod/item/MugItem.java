package com.example.examplemod.item;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;


public class MugItem extends Item {
    public MugItem(Properties properties) {
        super(properties);
    }

    public UseAnim getUseAnimation(ItemStack stack){
        return UseAnim.DRINK; //喝动画
    }

    // 右键方块（喝水 / 盛水或熔岩）
    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        BlockHitResult blockhitresult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.SOURCE_ONLY);
        if (blockhitresult.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.pass(itemstack);
        } else {
            if (blockhitresult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockpos = blockhitresult.getBlockPos();
                BlockState blockstate = pLevel.getBlockState(blockpos);
                Block block = blockstate.getBlock();
                if (!pLevel.mayInteract(pPlayer, blockpos)) { //判断玩家实体是否允许交互
                    return InteractionResultHolder.pass(itemstack);
                }
                //填充水
                if (pLevel.getFluidState(blockpos).is(FluidTags.WATER)) {
                    pLevel.playSound(
                        pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F
                    );
                    pLevel.gameEvent(pPlayer, GameEvent.FLUID_PICKUP, blockpos);
                    ItemStack filled = new ItemStack(ModItems.MUG_WATER.get());
                    ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled);
                    return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());
                }
                if (block == Blocks.WATER_CAULDRON) {
                    IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;
                    int cur = blockstate.getValue(LEVEL);
                    if (cur > 1) {
                        // 从水炼药锅中盛取水
                        pLevel.playSound(
                                pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F
                        );
                        ItemStack filled = new ItemStack(ModItems.MUG_WATER.get());
                        pLevel.setBlock(blockpos, blockstate.setValue(LEVEL, cur - 1), 3);
                        ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled); //填充物品
                        return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());
                    }
                    if (cur == 1) {
                        // 从分级岩浆炼药锅中盛取岩浆
                        pLevel.playSound(
                                pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F
                        );
                        ItemStack filled = new ItemStack(ModItems.MUG_WATER.get());
                        pLevel.setBlock(blockpos, Blocks.CAULDRON.defaultBlockState(), 3);
                        ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled);
                        return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());
                    }
                }
                //填充岩浆
                if (pLevel.getFluidState(blockpos).is(FluidTags.LAVA)) {
                    pLevel.playSound(
                        pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BUCKET_FILL_LAVA, SoundSource.NEUTRAL, 1.0F, 1.0F
                    );
                    pLevel.gameEvent(pPlayer, GameEvent.FLUID_PICKUP, blockpos);
                    ItemStack filled = new ItemStack(ModItems.MUG_LAVA.get());
                    ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled);
                    return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());
                }
                if(block == Blocks.LAVA_CAULDRON) {
                    // 从岩浆炼药锅中盛取岩浆
                    pLevel.playSound(
                            pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BUCKET_FILL_LAVA, SoundSource.NEUTRAL, 1.0F, 1.0F
                    );
                    ItemStack filled = new ItemStack(ModItems.MUG_LAVA.get());
                    pLevel.setBlock(blockpos, ModBlocks.TIERED_LAVA_CAULDRON.get().defaultBlockState()
                            .setValue(BlockStateProperties.LEVEL_CAULDRON,2), 3);
                    ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled);
                    return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());

                }
                else if(block == ModBlocks.TIERED_LAVA_CAULDRON.get()) {
                    IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;
                    int cur = blockstate.getValue(LEVEL);
                    if (cur == 2) {
                        // 从分级岩浆炼药锅中盛取岩浆
                        pLevel.playSound(
                                pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BUCKET_FILL_LAVA, SoundSource.NEUTRAL, 1.0F, 1.0F
                        );
                        ItemStack filled = new ItemStack(ModItems.MUG_LAVA.get());
                        pLevel.setBlock(blockpos, blockstate.setValue(LEVEL, cur - 1), 3);
                        ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled);
                        return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());
                    }
                    if (cur == 1) {
                        // 从分级岩浆炼药锅中盛取岩浆
                        pLevel.playSound(
                                pPlayer, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundEvents.BUCKET_FILL_LAVA, SoundSource.NEUTRAL, 1.0F, 1.0F
                        );
                        ItemStack filled = new ItemStack(ModItems.MUG_LAVA.get());
                        pLevel.setBlock(blockpos, Blocks.CAULDRON.defaultBlockState(), 3);
                        ItemStack result = ItemUtils.createFilledResult(itemstack, pPlayer, filled);
                        return InteractionResultHolder.sidedSuccess(result, pLevel.isClientSide());
                    }
                }
            }

            return InteractionResultHolder.pass(itemstack);
        }
        
    }

        // 右键实体（对牛挤奶）
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (level.isClientSide) return InteractionResult.PASS;

        if (target instanceof Cow) {
            // 模拟玻璃瓶对牛的行为，得到牛奶杯
            fillAndConsume(stack, player, new ItemStack(ModItems.MUG_MILK.get()));
            level.playSound(null, player.blockPosition(), SoundEvents.COW_MILK, SoundSource.PLAYERS, 1.0F, 1.0F);
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }
    
     // 工具方法：消费一个空杯并给玩家填充一个杯（若创造模式不消费）
    private void fillAndConsume(ItemStack stack, Player player, ItemStack resultItem) {
        if (player.getAbilities().instabuild) {
            // 创造模式：不消耗，直接给物品（或不做任何事）
            if (!player.getInventory().add(resultItem)) {
                player.drop(resultItem, false);
            }
            return;
        }

        // 正常模式：减少空杯数量并尝试放入背包/主手
        stack.shrink(1);

        if (stack.isEmpty()) {
            // 如果手上物品被消耗完，直接设置玩家手上的物品为结果
            player.setItemInHand(InteractionHand.MAIN_HAND, resultItem);
        } else {
            // 尝试放进背包，放不下就掉地上
            if (!player.getInventory().add(resultItem)) {
                player.drop(resultItem, false);
            }
        }
    }

    
}
