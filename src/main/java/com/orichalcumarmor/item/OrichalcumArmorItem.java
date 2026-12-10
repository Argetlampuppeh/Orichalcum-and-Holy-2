package com.orichalcumarmor.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class OrichalcumArmorItem extends ArmorItem {
    public OrichalcumArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Full Set Bonuses:").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("  • 2x Sprint Speed").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("  • Permanent Darkvision").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("  • Lava, Fire & Drowning Immunity").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("Unbreakable • Sanctifiable for Looting X").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
