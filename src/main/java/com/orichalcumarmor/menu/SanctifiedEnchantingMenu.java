package com.orichalcumarmor.menu;

import com.orichalcumarmor.OrichalcumConfig;
import com.orichalcumarmor.network.SanctifyEnchantPayload;
import com.orichalcumarmor.registry.ModBlocks;
import com.orichalcumarmor.registry.ModItems;
import com.orichalcumarmor.registry.ModMenus;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Set;

public class SanctifiedEnchantingMenu extends AbstractContainerMenu {
    private static final Set<String> PROJECTE_MATTER_TOOLS = Set.of(
            "dm_pick", "dm_axe", "dm_shovel", "dm_hoe", "dm_shears", "dm_hammer", "dm_sword",
            "rm_pick", "rm_axe", "rm_shovel", "rm_hoe", "rm_shears", "rm_hammer", "rm_sword",
            "rm_katar", "rm_morning_star"
    );

    private final ContainerLevelAccess access;
    private final SimpleContainer relicContainer = new SimpleContainer(1) {
        @Override
        public int getMaxStackSize() {
            return 1;
        }
    };

    public SanctifiedEnchantingMenu(int containerId, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInv, ContainerLevelAccess.NULL);
    }

    public SanctifiedEnchantingMenu(int containerId, Inventory playerInv, ContainerLevelAccess access) {
        super(ModMenus.SANCTIFIED_ENCHANTING.get(), containerId);
        this.access = access;

        // Slot 0: Relic Pedestal Slot
        this.addSlot(new Slot(relicContainer, 0, 80, 22) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isOrichalcumGear(stack) || isProjectEMatterTool(stack);
            }
        });

        // Player Inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 94 + row * 18));
            }
        }

        // Player Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 152));
        }
    }

    public static boolean isOrichalcumGear(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(ModItems.ORICHALCUM_SWORD.get())
                || stack.is(ModItems.ORICHALCUM_HELMET.get())
                || stack.is(ModItems.ORICHALCUM_CHESTPLATE.get())
                || stack.is(ModItems.ORICHALCUM_LEGGINGS.get())
                || stack.is(ModItems.ORICHALCUM_BOOTS.get());
    }

    public static boolean isProjectEMatterTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"projecte".equals(id.getNamespace())) {
            return false;
        }
        return PROJECTE_MATTER_TOOLS.contains(id.getPath());
    }

    public ItemStack getRelicStack() {
        return this.relicContainer.getItem(0);
    }

    public void applySacredEnchant(ServerPlayer player, int action) {
        ItemStack stack = this.relicContainer.getItem(0);
        if (stack.isEmpty()) {
            return;
        }

        int xpCost = OrichalcumConfig.ENCHANT_XP_COST.get();
        if (!player.getAbilities().instabuild && player.experienceLevel < xpCost) {
            return;
        }

        var enchantRegistry = player.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT);

        if (action == SanctifyEnchantPayload.ACTION_LOOTING_X && isOrichalcumGear(stack)) {
            int level = OrichalcumConfig.LOOTING_LEVEL.get();
            Holder<Enchantment> looting = enchantRegistry.getHolderOrThrow(Enchantments.LOOTING);
            EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(looting, level));
            finishEnchant(player, xpCost);
        } else if (action == SanctifyEnchantPayload.ACTION_FORTUNE_X && isProjectEMatterTool(stack)) {
            int level = OrichalcumConfig.FORTUNE_LEVEL.get();
            Holder<Enchantment> fortune = enchantRegistry.getHolderOrThrow(Enchantments.FORTUNE);
            EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.set(fortune, level));
            finishEnchant(player, xpCost);
        }
    }

    private void finishEnchant(ServerPlayer player, int xpCost) {
        if (!player.getAbilities().instabuild && xpCost > 0) {
            player.giveExperienceLevels(-xpCost);
        }
        this.relicContainer.setChanged();
        this.broadcastChanges();
        this.access.execute((level, pos) ->
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.05F));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.relicContainer));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.SANCTIFIED_ENCHANTING_TABLE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack current = slot.getItem();
            result = current.copy();
            if (index == 0) {
                if (!this.moveItemStackTo(current, 1, 37, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (isOrichalcumGear(current) || isProjectEMatterTool(current)) {
                if (!this.moveItemStackTo(current, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
            if (current.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }
}
