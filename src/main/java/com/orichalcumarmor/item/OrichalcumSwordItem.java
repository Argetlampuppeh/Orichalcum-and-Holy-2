package com.orichalcumarmor.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class OrichalcumSwordItem extends SwordItem {
    public OrichalcumSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        // Innate Fire Aspect III (12 seconds of sacred flame)
        target.igniteForSeconds(12.0F);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Innate Blessings:").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("  • Fire Aspect III").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("  • Smite IV (+10 vs Undead)").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("  • Bane of Arthropods IV (+10 vs Arthropods)").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("Unbreakable • Sanctifiable for Looting X").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
