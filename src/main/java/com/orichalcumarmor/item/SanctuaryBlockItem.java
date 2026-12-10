package com.orichalcumarmor.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class SanctuaryBlockItem extends BlockItem {
    private final String lineOne;
    private final String lineTwo;
    private final ChatFormatting accent;

    public SanctuaryBlockItem(Block block, Item.Properties properties, String lineOne, String lineTwo, ChatFormatting accent) {
        super(block, properties);
        this.lineOne = lineOne;
        this.lineTwo = lineTwo;
        this.accent = accent;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(lineOne).withStyle(accent));
        tooltip.add(Component.literal(lineTwo).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
