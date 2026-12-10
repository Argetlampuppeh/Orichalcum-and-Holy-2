package com.orichalcumarmor;

import net.neoforged.neoforge.common.ModConfigSpec;

public class OrichalcumConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue SPRINT_SPEED_MULTIPLIER = BUILDER
            .comment("Sprint speed multiplier while wearing the full Orichalcum Armor set (2.0 = double sprint speed).")
            .defineInRange("sprintSpeedMultiplier", 2.00, 1.0, 5.0);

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
            .comment("Looting enchantment level bestowed on Orichalcum gear at the Sanctified Enchanting Table.")
            .defineInRange("lootingLevel", 10, 1, 20);

    public static final ModConfigSpec.IntValue FORTUNE_LEVEL = BUILDER
            .comment("Fortune enchantment level bestowed on Dark Matter / Red Matter tools at the Sanctified Enchanting Table.")
            .defineInRange("fortuneLevel", 10, 1, 20);

    public static final ModConfigSpec.IntValue ENCHANT_XP_COST = BUILDER
            .comment("Experience level cost to sanctify an item at the Sanctified Enchanting Table (0 in Creative mode).")
            .defineInRange("enchantXpCost", 10, 0, 100);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
