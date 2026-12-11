package com.orichalcumarmor.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.EntityCapability;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigInteger;

/**
 * Reflection bridge to ProjectE 1.21.1 so Clarent consumes EMC from:
 * 1. Stored remainder EMC on Clarent itself (prevents wasting fuel item overflow)
 * 2. ProjectE EMCHelper.consumePlayerFuel(Player, long)
 *    -> Automatically drains Curios Klein Stars, Inventory/Offhand Klein Stars,
 *       and standard ProjectE EMC fuels (Alchemical Coal, Mobius, Aeternalis, Coal, Redstone, etc.)
 * 3. Player's personal Transmutation Table/Tablet EMC pool (IKnowledgeProvider)
 * 4. Vanilla fallback (Coal / Redstone) only if ProjectE is not installed.
 */
public final class ProjectEEmcBridge {
    private static final String STORED_EMC_KEY = "ClarentStoredEmc";

    private static boolean initialized = false;
    private static Method consumePlayerFuelMethod;
    private static Object knowledgeCapability;
    private static Method getEmcMethod;
    private static Method setEmcMethod;
    private static Method syncEmcMethod;

    private ProjectEEmcBridge() {}

    public static boolean isProjectELoaded() {
        return ModList.get().isLoaded("projecte");
    }

    private static void initReflection() {
        if (initialized) return;
        initialized = true;
        if (!isProjectELoaded()) return;

        try {
            Class<?> emcHelperClass = Class.forName("moze_intel.projecte.utils.EMCHelper");
            consumePlayerFuelMethod = emcHelperClass.getMethod("consumePlayerFuel", Player.class, long.class);
        } catch (Throwable ignored) {
            consumePlayerFuelMethod = null;
        }

        try {
            Class<?> peCapsClass = Class.forName("moze_intel.projecte.api.capabilities.PECapabilities");
            Field knowledgeField = peCapsClass.getField("KNOWLEDGE_CAPABILITY");
            knowledgeCapability = knowledgeField.get(null);

            Class<?> knowledgeClass = Class.forName("moze_intel.projecte.api.capabilities.IKnowledgeProvider");
            getEmcMethod = knowledgeClass.getMethod("getEmc");
            setEmcMethod = knowledgeClass.getMethod("setEmc", BigInteger.class);
            syncEmcMethod = knowledgeClass.getMethod("syncEmc", ServerPlayer.class);
        } catch (Throwable ignored) {
            knowledgeCapability = null;
        }
    }

    public static long getStoredRemainderEmc(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = data.copyTag();
        return Math.max(0L, tag.getLong(STORED_EMC_KEY));
    }

    private static void setStoredRemainderEmc(ItemStack stack, long value) {
        long clamped = Math.max(0L, value);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (clamped <= 0L) {
                tag.remove(STORED_EMC_KEY);
            } else {
                tag.putLong(STORED_EMC_KEY, clamped);
            }
        });
    }

    /**
     * Attempts to consume the requested EMC from the player.
     * Returns true if successful (or player is in Creative mode).
     */
    public static boolean consumeEmc(ServerPlayer player, ItemStack weaponStack, long cost) {
        if (player.isCreative() || cost <= 0L) {
            return true;
        }

        // 1. Check any excess remainder EMC previously banked on Clarent from fuel items
        long stored = getStoredRemainderEmc(weaponStack);
        if (stored >= cost) {
            setStoredRemainderEmc(weaponStack, stored - cost);
            return true;
        }

        long needed = cost - stored;
        initReflection();

        // 2. ProjectE EMCHelper.consumePlayerFuel -> Curios Klein Stars, Inventory Klein Stars, EMC Fuels
        if (consumePlayerFuelMethod != null) {
            try {
                Object result = consumePlayerFuelMethod.invoke(null, player, needed);
                if (result instanceof Long consumed && consumed >= needed) {
                    long leftover = consumed - needed;
                    setStoredRemainderEmc(weaponStack, leftover);
                    return true;
                }
            } catch (Throwable ignored) {
                // Fall through to player Transmutation EMC
            }
        }

        // 3. Fallback: Player's Personal Transmutation Table/Tablet EMC pool
        if (knowledgeCapability instanceof EntityCapability<?, ?> cap
                && getEmcMethod != null && setEmcMethod != null) {
            try {
                @SuppressWarnings("unchecked")
                EntityCapability<Object, Void> typedCap = (EntityCapability<Object, Void>) cap;
                Object provider = player.getCapability(typedCap);
                if (provider != null) {
                    Object emcObj = getEmcMethod.invoke(provider);
                    if (emcObj instanceof BigInteger currentEmc) {
                        BigInteger req = BigInteger.valueOf(needed);
                        if (currentEmc.compareTo(req) >= 0) {
                            setEmcMethod.invoke(provider, currentEmc.subtract(req));
                            if (syncEmcMethod != null) {
                                syncEmcMethod.invoke(provider, player);
                            }
                            setStoredRemainderEmc(weaponStack, 0L);
                            return true;
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Ignore reflection errors
            }
        }

        // 4. Graceful standalone fallback ONLY when ProjectE is not installed
        if (!isProjectELoaded()) {
            return consumeVanillaFallbackFuel(player, weaponStack, needed);
        }

        return false;
    }

    private static boolean consumeVanillaFallbackFuel(ServerPlayer player, ItemStack weaponStack, long needed) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            long unitValue = 0L;
            if (s.is(Items.COAL) || s.is(Items.CHARCOAL)) unitValue = 128L;
            else if (s.is(Items.REDSTONE)) unitValue = 64L;
            else if (s.is(Items.GLOWSTONE_DUST)) unitValue = 384L;
            else if (s.is(Items.DIAMOND)) unitValue = 8192L;

            if (unitValue > 0L) {
                int countNeeded = (int) Math.ceil((double) needed / unitValue);
                if (s.getCount() >= countNeeded) {
                    long total = unitValue * countNeeded;
                    s.shrink(countNeeded);
                    setStoredRemainderEmc(weaponStack, total - needed);
                    player.containerMenu.broadcastChanges();
                    return true;
                }
            }
        }
        return false;
    }
}
