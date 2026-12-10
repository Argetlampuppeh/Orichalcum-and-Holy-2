package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.menu.SanctifiedEnchantingMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, OrichalcumMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<SanctifiedEnchantingMenu>> SANCTIFIED_ENCHANTING =
            MENUS.register("sanctified_enchanting",
                    () -> IMenuTypeExtension.create(SanctifiedEnchantingMenu::new));
}
