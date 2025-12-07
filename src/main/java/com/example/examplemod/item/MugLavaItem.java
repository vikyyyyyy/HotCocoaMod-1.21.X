package com.example.examplemod.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

import com.example.examplemod.ExampleMod;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import java.util.logging.Logger;

public class MugLavaItem extends Item {
    public MugLavaItem(Properties properties) {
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
    private static final Logger logger = Logger.getLogger(MugLavaItem.class.getName());
    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        FoodProperties foodproperties = itemstack.get(DataComponents.FOOD);
        BlockHitResult blockHitResult = getPlayerPOVHitResult(pLevel, pPlayer, ClipContext.Fluid.NONE);
        logger.info("MugLavaItem use method called.");
        if (blockHitResult.getType() == HitResult.Type.BLOCK) { // 点中了方块
            logger.info("Block hit detected.");
            BlockPos pos = blockHitResult.getBlockPos(); // 获取方块位置
            BlockState state = pLevel.getBlockState(pos); // 获取方块状态
            Block block = state.getBlock(); // 获取方块
            // 检查是否是 Cauldron
            logger.info("Hit block is a "+block);
            //if (block instanceof CauldronBlock && state.hasProperty(BlockStateProperties.LEVEL_CAULDRON)) {
            if (block instanceof AbstractCauldronBlock cauldronBlock) {
                if(!state.hasProperty(BlockStateProperties.LEVEL_CAULDRON)) {
                    logger.info("Cauldron block does not have LEVEL_CAULDRON property.");
                    if (!pLevel.isClientSide) {
                        // 只有空的普通炼药锅才允许直接替换为岩浆炼药锅
                        if (block == Blocks.CAULDRON) {
                            pLevel.setBlock(pos, ModBlocks.TIERED_LAVA_CAULDRON.get().defaultBlockState()
                                    .setValue(BlockStateProperties.LEVEL_CAULDRON,1), 3);
                            pLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                            consumeMugAndGiveEmpty(pPlayer, itemstack);
                            return InteractionResultHolder.sidedSuccess(itemstack, pLevel.isClientSide());
                        }
                    }

                }
                else if (!pLevel.isClientSide && block == ModBlocks.TIERED_LAVA_CAULDRON.get()) { // 安全调用LEVEL
                    IntegerProperty LEVEL = BlockStateProperties.LEVEL_CAULDRON;
                    int cur = state.getValue(LEVEL);
                    int max = 3;
                    //累加到上限
                    if(cur<2) {
                        pLevel.setBlock(pos, state.setValue(LEVEL, Math.min(cur+1,max)),3); // pFlags是？
                        pLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                        consumeMugAndGiveEmpty(pPlayer, itemstack);
                    }
                    else{
                        pLevel.setBlock(pos, Blocks.LAVA_CAULDRON.defaultBlockState(),3); // pFlags是？
                        pLevel.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
                        consumeMugAndGiveEmpty(pPlayer, itemstack);
                    }
                }

            }
        }
        if (foodproperties != null) {
            if (pPlayer.canEat(foodproperties.canAlwaysEat())) {
                pPlayer.startUsingItem(pHand);
                return InteractionResultHolder.consume(itemstack);
            } else {
                return InteractionResultHolder.fail(itemstack);
            }
        } else {
            return InteractionResultHolder.pass(pPlayer.getItemInHand(pHand));
        } // 未点中炼药锅 -> 开始饮用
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
    public static final ResourceKey<DamageType> LAVAMUG_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "mug_lava"));
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity); // 应用食物效果并得到消耗后的物品堆
        if (entity instanceof Player player) {
            if (!player.getAbilities().instabuild) { // 非创造模式
                //给玩家造成额外岩浆伤害并点火

                // 先尝试用 data-driven 的 damage type（examplemod:mug_lava）
                Holder.Reference<DamageType> typeHolder = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(LAVAMUG_DAMAGE);
                DamageSource ds = new DamageSource(typeHolder);
                
                player.hurt(ds, 18.0F);
                player.setRemainingFireTicks(100);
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
