package com.orichalcumarmor.event;

import com.orichalcumarmor.OrichalcumConfig;
import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.Container;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = OrichalcumMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class OrichalcumEvents {
    private static final ResourceLocation SPRINT_BOOST_ID =
            ResourceLocation.fromNamespaceAndPath(OrichalcumMod.MOD_ID, "orichalcum_sprint_boost");

    public static boolean hasFullOrichalcumArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ORICHALCUM_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ORICHALCUM_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.ORICHALCUM_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ORICHALCUM_BOOTS.get());
    }

    private static void refreshAmbientEffect(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        MobEffectInstance existing = player.getEffect(effect);
        if (existing == null || existing.getDuration() < 260) {
            player.addEffect(new MobEffectInstance(effect, 360, 0, true, false, false));
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        boolean fullSet = hasFullOrichalcumArmor(player);

        // 1. Double Sprint Speed on both client and server for instant, zero-lag responsiveness
        AttributeInstance moveSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (moveSpeed != null) {
            if (fullSet && player.isSprinting()) {
                double mult = OrichalcumConfig.SPEC.isLoaded()
                        ? OrichalcumConfig.SPRINT_SPEED_MULTIPLIER.get()
                        : 2.0;
                double bonus = Math.max(0.0, mult - 1.0);
                AttributeModifier existing = moveSpeed.getModifier(SPRINT_BOOST_ID);
                if (existing == null || Math.abs(existing.amount() - bonus) > 0.001) {
                    moveSpeed.addOrUpdateTransientModifier(new AttributeModifier(
                            SPRINT_BOOST_ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                }
            } else if (moveSpeed.getModifier(SPRINT_BOOST_ID) != null) {
                moveSpeed.removeModifier(SPRINT_BOOST_ID);
            }
        }

        if (player.level().isClientSide() || !fullSet) {
            return;
        }

        boolean darkvision = !OrichalcumConfig.SPEC.isLoaded() || OrichalcumConfig.ENABLE_DARKVISION.get();
        boolean elementalImmunity = !OrichalcumConfig.SPEC.isLoaded() || OrichalcumConfig.ENABLE_ELEMENTAL_IMMUNITY.get();

        // 2. Permanent Darkvision (instant on equip, 360-tick buffer prevents vanilla <10s flicker)
        if (darkvision) {
            refreshAmbientEffect(player, MobEffects.NIGHT_VISION);
        }

        // 3. Lava, Fire & Drowning Immunity upkeep
        if (elementalImmunity) {
            if (player.isOnFire()) {
                player.clearFire();
            }
            if (player.getAirSupply() < player.getMaxAirSupply()) {
                player.setAirSupply(player.getMaxAirSupply());
            }
            refreshAmbientEffect(player, MobEffects.FIRE_RESISTANCE);
            refreshAmbientEffect(player, MobEffects.WATER_BREATHING);
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (!OrichalcumConfig.ENABLE_ELEMENTAL_IMMUNITY.get() || !hasFullOrichalcumArmor(player)) {
            return;
        }

        DamageSource source = event.getSource();
        boolean isElemental = source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.IN_FIRE)
                || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.DROWN);

        if (isElemental) {
            event.setCanceled(true);
            player.clearFire();
            player.setAirSupply(player.getMaxAirSupply());
        }
    }

    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (!attacker.getMainHandItem().is(ModItems.ORICHALCUM_SWORD.get())) {
            return;
        }

        // Orichalcum Sword innate blessings: Fire Aspect III, Smite IV, Bane of Arthropods IV
        target.igniteForSeconds(12.0F);

        float bonusDamage = 0.0F;
        if (target.getType().is(EntityTypeTags.SENSITIVE_TO_SMITE)) {
            bonusDamage += 10.0F; // Smite IV (+2.5 x 4)
        }
        if (target.getType().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
            bonusDamage += 10.0F; // Bane of Arthropods IV (+2.5 x 4)
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
        }

        if (bonusDamage > 0.0F) {
            event.setNewDamage(event.getNewDamage() + bonusDamage);
        }
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!event.getCrafting().is(ModItems.PURE_GOLD_BLOCK.get())) {
            return;
        }
        if (!OrichalcumConfig.PURE_GOLD_FULL_STACKS.get()) {
            return;
        }

        // ResultSlot.onTake removes 1 per slot right after this event fires;
        // remove 63 here so all 9 full stacks (576 Condensed Gold Blocks) are consumed cleanly.
        Container craftGrid = event.getInventory();
        for (int i = 0; i < craftGrid.getContainerSize(); i++) {
            ItemStack slotStack = craftGrid.getItem(i);
            if (slotStack.is(ModItems.CONDENSED_GOLD_BLOCK.get()) && slotStack.getCount() >= 64) {
                craftGrid.removeItem(i, 63);
            }
        }

        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.1F);
        }
    }
}
