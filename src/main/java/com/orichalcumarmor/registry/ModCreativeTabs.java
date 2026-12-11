package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OrichalcumMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ORICHALCUM_TAB =
            CREATIVE_MODE_TABS.register("orichalcum_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.orichalcumarmor"))
                    .icon(() -> new ItemStack(ModItems.CLARENT.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.ORICHALCUM_HELMET.get());
                        output.accept(ModItems.ORICHALCUM_CHESTPLATE.get());
                        output.accept(ModItems.ORICHALCUM_LEGGINGS.get());
                        output.accept(ModItems.ORICHALCUM_BOOTS.get());
                        output.accept(ModItems.ORICHALCUM_SWORD.get());
                        output.accept(ModItems.CLARENT.get());
                        output.accept(ModItems.CONDENSED_GOLD_BLOCK.get());
                        output.accept(ModItems.PURE_GOLD_BLOCK.get());
                        output.accept(ModItems.GOLDEN_CROSS.get());
                        output.accept(ModItems.CHURCH_ALTAR.get());
                        output.accept(ModItems.SANCTIFIED_ENCHANTING_TABLE.get());
                    })
                    .build());
}
