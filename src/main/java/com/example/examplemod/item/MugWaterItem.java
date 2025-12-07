package com.example.examplemod.item;


import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class MugWaterItem extends Item {
    public MugWaterItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK; // 改为喝水的动画
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) { // 改签名
        return 32;
    }

    private void consumeMugAndGiveEmpty(Player player, ItemStack stack){
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            ItemStack mug = new ItemStack(ModItems.MUG.get());
            if(!player.getInventory().add(mug)){
                player.drop(mug,false);
            }
        }
    }
    @Override
    public InteractionResultHolder<ItemStack> use (Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        FoodProperties foodProperties = itemstack.get(DataComponents.FOOD);
        BlockHitResult blockHitResult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.NONE);
        if (blockHitResult.getType() == HitResult.Type.BLOCK) { // 点中了方块
            BlockPos pos = blockHitResult.getBlockPos();
            BlockState state = pLevel.getBlockState(pos);
            Block block = state.getBlock();
            // 检查是否是 Cauldron
            if (block instanceof AbstractCauldronBlock) {
                if(!state.hasProperty(BlockStateProperties.LEVEL_CAULDRON)){
                    if(!pLevel.isClientSide()){
                        if(block == Blocks.CAULDRON){
                            // 只有空的普通炼药锅才允许直接替换为水炼药锅
                            pLevel.setBlock(pos, Blocks.WATER_CAULDRON.defaultBlockState()
                            .setValue(BlockStateProperties.LEVEL_CAULDRON,1), 3);
                            pLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                            consumeMugAndGiveEmpty(pPlayer, itemstack);
                            return InteractionResultHolder.sidedSuccess(itemstack, pLevel.isClientSide());
                        }
                    }
                }
                else if (!pLevel.isClientSide && block == Blocks.WATER_CAULDRON) {
                    IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;
                    int cur = state.getValue(LEVEL);
                    int max = 3;
                    //累加到上限
                    if(cur < max){
                        pLevel.setBlock(pos, Blocks.WATER_CAULDRON.defaultBlockState()
                                .setValue(BlockStateProperties.LEVEL_CAULDRON, cur + 1), 3);
                        pLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                        consumeMugAndGiveEmpty(pPlayer, itemstack);
                    }
                    return InteractionResultHolder.sidedSuccess(itemstack, pLevel.isClientSide());
                }
            }

        }
        if(foodProperties != null){
            if(pPlayer.canEat(foodProperties.canAlwaysEat())){
                pPlayer.startUsingItem(pHand);
                return InteractionResultHolder.consume(itemstack);
            } else {
                return InteractionResultHolder.fail(itemstack);
            }
        }
        return InteractionResultHolder.pass(pPlayer.getItemInHand(pHand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity); // 应用食物效果并得到消耗后的物品堆
        if (entity instanceof Player player) {
            if (!player.getAbilities().instabuild) { // 非创造模式才给容器
                ItemStack mug = new ItemStack(ModItems.MUG.get());
                if (result.isEmpty()) {
                    // 如果原物品堆已经消耗殆尽，直接返回杯子
                    return mug;
                } else {
                    // 否则尝试放入玩家背包，放不下就丢地上
                    if (!player.getInventory().add(mug)) {
                        player.drop(mug, false);
                    }
                }
            }
        }
        return result;
    }
}
