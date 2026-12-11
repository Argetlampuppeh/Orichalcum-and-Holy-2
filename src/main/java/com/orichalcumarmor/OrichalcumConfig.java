package com.orichalcumarmor;

import net.neoforged.neoforge.common.ModConfigSpec;

public class OrichalcumConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue SPRINT_SPEED_MULTIPLIER = BUILDER
            .comment("Sprint movement speed multiplier when wearing the full Orichalcum Armor set.")
            .defineInRange("sprintSpeedMultiplier", 2.0, 1.0, 5.0);

    public static final ModConfigSpec.BooleanValue ENABLE_DARKVISION = BUILDER
            .comment("Grant permanent Night Vision while wearing the full Orichalcum Armor set.")
            .define("enableDarkvision", true);

    public static final ModConfigSpec.BooleanValue ENABLE_ELEMENTAL_IMMUNITY = BUILDER
            .comment("Grant full Lava, Fire, and Drowning immunity while wearing the full Orichalcum Armor set.")
            .define("enableElementalImmunity", true);

    public static final ModConfigSpec.BooleanValue PURE_GOLD_FULL_STACKS = BUILDER
            .comment("Require 9 full stacks (64 x 9 = 576) of Condensed Gold Blocks in a Crafting Table to forge 1 Pure Gold.")
            .define("pureGoldRequiresFullStacks", true);

    public static final ModConfigSpec.IntValue LOOTING_LEVEL = BUILDER
            .comment("Looting enchantment level bestowed on Orichalcum gear (including Clarent) at the Sanctified Enchanting Table.")
            .defineInRange("lootingLevel", 10, 1, 20);

    public static final ModConfigSpec.IntValue FORTUNE_LEVEL = BUILDER
            .comment("Fortune enchantment level bestowed on Dark Matter / Red Matter tools at the Sanctified Enchanting Table.")
            .defineInRange("fortuneLevel", 10, 1, 20);

    public static final ModConfigSpec.IntValue ENCHANT_XP_COST = BUILDER
            .comment("Experience level cost to sanctify an item at the Sanctified Enchanting Table (0 in Creative mode).")
            .defineInRange("enchantXpCost", 10, 0, 100);

    // Clarent, Blood Arthur special attack settings
    public static final ModConfigSpec.LongValue CLARENT_EMC_COST = BUILDER
            .comment("EMC consumed from Klein Stars, EMC fuels, or Transmutation EMC when firing Clarent's crimson beam.")
            .defineInRange("clarentEmcCost", 100L, 0L, 1000000L);

    public static final ModConfigSpec.DoubleValue CLARENT_BEAM_DAMAGE = BUILDER
            .comment("Damage dealt by Clarent's crimson beam in half-hearts (100.0 = 50 hearts).")
            .defineInRange("clarentBeamDamage", 100.0, 2.0, 2000.0);

    public static final ModConfigSpec.DoubleValue CLARENT_BEAM_LENGTH = BUILDER
            .comment("Length of Clarent's penetrating crimson beam in blocks (minimum 30).")
            .defineInRange("clarentBeamLength", 36.0, 30.0, 96.0);

    public static final ModConfigSpec.DoubleValue CLARENT_BEAM_HALF_WIDTH = BUILDER
            .comment("Half-width of Clarent's beam corridor in blocks (2.5 = 5x5 wide).")
            .defineInRange("clarentBeamHalfWidth", 2.50, 1.0, 6.0);

    public static final ModConfigSpec.IntValue CLARENT_COOLDOWN_TICKS = BUILDER
            .comment("Cooldown in ticks between Clarent beam casts (20 ticks = 1 second).")
            .defineInRange("clarentCooldownTicks", 24, 4, 400);

    public static final ModConfigSpec.IntValue CLARENT_BEAM_DURATION_TICKS = BUILDER
            .comment("Visual persistence of the crimson beam & detonation effect in ticks.")
            .defineInRange("clarentBeamDurationTicks", 26, 12, 80);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
