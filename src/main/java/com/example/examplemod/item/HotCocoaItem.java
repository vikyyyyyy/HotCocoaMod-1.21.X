package com.example.examplemod.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class HotCocoaItem extends Item {
    public HotCocoaItem(Properties properties) {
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