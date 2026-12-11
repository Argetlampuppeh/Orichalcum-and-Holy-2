package com.orichalcumarmor.item;

import com.orichalcumarmor.OrichalcumConfig;
import com.orichalcumarmor.compat.ProjectEEmcBridge;
import com.orichalcumarmor.entity.ClarentBeamEntity;
import com.orichalcumarmor.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

/**
 * Clarent — Royal crimson upgrade of the Orichalcum Sword.
 * - Normal Attack: 12 Hearts (24 Damage) + all innate Orichalcum Sword blessings & Looting X sanctifiability
 * - Right-Click ("Clarent, Blood Arthur!"): Consumes 100 EMC (Klein Stars, EMC Fuels, or Transmutation EMC)
 *   to unleash a 5x5 wide, 36-block penetrating crimson lightning beam dealing 50 Hearts (100 Damage)
 *   with a non-destructive visual detonation at the end of its path.
 */
public class ClarentItem extends OrichalcumSwordItem {
    private static final DustParticleOptions CAST_CRIMSON =
            new DustParticleOptions(new Vector3f(0.95F, 0.08F, 0.16F), 1.9F);

    public ClarentItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            long emcCost = OrichalcumConfig.SPEC.isLoaded() ? OrichalcumConfig.CLARENT_EMC_COST.get() : 100L;
            if (!ProjectEEmcBridge.consumeEmc(serverPlayer, stack, emcCost)) {
                serverPlayer.displayClientMessage(
                        Component.literal("Clarent requires " + emcCost + " EMC (Klein Star, EMC Fuel, or Transmutation EMC)")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 0.9F);
                return InteractionResultHolder.fail(stack);
            }

            float beamDamage = OrichalcumConfig.SPEC.isLoaded()
                    ? OrichalcumConfig.CLARENT_BEAM_DAMAGE.get().floatValue()
                    : 100.0F;
            float beamLength = OrichalcumConfig.SPEC.isLoaded()
                    ? OrichalcumConfig.CLARENT_BEAM_LENGTH.get().floatValue()
                    : 36.0F;
            float beamHalfWidth = OrichalcumConfig.SPEC.isLoaded()
                    ? OrichalcumConfig.CLARENT_BEAM_HALF_WIDTH.get().floatValue()
                    : 2.50F;
            int cooldownTicks = OrichalcumConfig.SPEC.isLoaded()
                    ? OrichalcumConfig.CLARENT_COOLDOWN_TICKS.get()
                    : 24;
            int durationTicks = OrichalcumConfig.SPEC.isLoaded()
                    ? OrichalcumConfig.CLARENT_BEAM_DURATION_TICKS.get()
                    : 26;

            Vec3 look = player.getLookAngle().normalize();
            Vec3 origin = player.getEyePosition().add(look.scale(1.1)).add(0.0, -0.18, 0.0);

            ClarentBeamEntity beam = ClarentBeamEntity.create(
                    serverLevel,
                    player,
                    origin,
                    look,
                    beamLength,
                    beamHalfWidth,
                    beamDamage,
                    durationTicks
            );
            serverLevel.addFreshEntity(beam);

            // Signature voice line / cast sound + crackling lightning discharge
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CLARENT_BLOOD_ARTHUR.get(), SoundSource.PLAYERS, 1.5F, 1.0F);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.1F, 1.25F);

            // Immediate muzzle lightning surge at the blade tip
            serverLevel.sendParticles(ParticleTypes.FLASH, origin.x, origin.y, origin.z, 1, 0, 0, 0, 0);
            serverLevel.sendParticles(CAST_CRIMSON, origin.x, origin.y, origin.z, 36, 0.9, 0.9, 0.9, 0.08);
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.x, origin.y, origin.z, 28, 0.8, 0.8, 0.8, 0.3);

            player.getCooldowns().addCooldown(this, cooldownTicks);
        }

        player.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        long emcCost = OrichalcumConfig.SPEC.isLoaded() ? OrichalcumConfig.CLARENT_EMC_COST.get() : 100L;
        double dmg = OrichalcumConfig.SPEC.isLoaded() ? OrichalcumConfig.CLARENT_BEAM_DAMAGE.get() : 100.0;
        int hearts = (int) Math.round(dmg / 2.0);
        int range = OrichalcumConfig.SPEC.isLoaded() ? (int) Math.round(OrichalcumConfig.CLARENT_BEAM_LENGTH.get()) : 36;

        tooltip.add(Component.literal("Noble Phantasm — Clarent, Blood Arthur!").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        tooltip.add(Component.literal("Right-Click: Fire a 5x5 crimson lightning beam (" + range + " blocks)").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("  • " + hearts + " Hearts (" + (int) Math.round(dmg) + " DMG) • Pierces blocks • Non-destructive detonation").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("  • Cost: " + emcCost + " EMC (Klein Stars, EMC Fuels, or Table EMC)").withStyle(ChatFormatting.AQUA));

        long banked = ProjectEEmcBridge.getStoredRemainderEmc(stack);
        if (banked > 0L) {
            tooltip.add(Component.literal("  • Stored Fuel Remainder: " + banked + " EMC").withStyle(ChatFormatting.DARK_AQUA));
        }

        super.appendHoverText(stack, context, tooltip, flag);
    }
}
