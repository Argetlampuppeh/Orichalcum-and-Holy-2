package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.item.ClarentItem;
import com.orichalcumarmor.item.OrichalcumArmorItem;
import com.orichalcumarmor.item.OrichalcumSwordItem;
import com.orichalcumarmor.item.SanctuaryBlockItem;
import net.minecraft.ChatFormatting;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(OrichalcumMod.MOD_ID);

    public static final Tier ORICHALCUM_TIER = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            10000,
            14.0F,
            12.0F,
            30,
            () -> Ingredient.of(Items.GOLD_BLOCK)
    );

    // Gold Compression Blocks
    public static final DeferredItem<SanctuaryBlockItem> CONDENSED_GOLD_BLOCK = ITEMS.register("condensed_gold_block",
            () -> new SanctuaryBlockItem(
                    ModBlocks.CONDENSED_GOLD_BLOCK.get(),
                    new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant(),
                    "Forged from 9 Gold Blocks.",
                    "Place 9 full stacks (64x9) in a Crafting Table to forge Pure Gold.",
                    ChatFormatting.GOLD
            ));

    public static final DeferredItem<SanctuaryBlockItem> PURE_GOLD_BLOCK = ITEMS.register("pure_gold_block",
            () -> new SanctuaryBlockItem(
                    ModBlocks.PURE_GOLD_BLOCK.get(),
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant(),
                    "Radiant, holy gold forged from 9 full stacks of Condensed Gold.",
                    "Used to craft Clarent, the Golden Cross, Church Altar, and Sanctified Enchanting Table.",
                    ChatFormatting.YELLOW
            ));

    // Sacred Catholic Church & Enchanting Blocks
    public static final DeferredItem<SanctuaryBlockItem> GOLDEN_CROSS = ITEMS.register("golden_cross",
            () -> new SanctuaryBlockItem(
                    ModBlocks.GOLDEN_CROSS.get(),
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant(),
                    "A radiant 2-block-tall gilded cross for decorating a Catholic Church.",
                    "Can be placed directly atop a Church Altar or sanctuary plinth.",
                    ChatFormatting.GOLD
            ));

    public static final DeferredItem<SanctuaryBlockItem> SANCTIFIED_ENCHANTING_TABLE = ITEMS.register("sanctified_enchanting_table",
            () -> new SanctuaryBlockItem(
                    ModBlocks.SANCTIFIED_ENCHANTING_TABLE.get(),
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant(),
                    "Bestows Looting X on Orichalcum gear & Clarent.",
                    "Bestows Fortune X on ProjectE Dark Matter & Red Matter tools.",
                    ChatFormatting.LIGHT_PURPLE
            ));

    public static final DeferredItem<SanctuaryBlockItem> CHURCH_ALTAR = ITEMS.register("church_altar",
            () -> new SanctuaryBlockItem(
                    ModBlocks.CHURCH_ALTAR.get(),
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant(),
                    "Carved marble sanctuary altar with linen cloth, gilded frontal & lit candles.",
                    "Place a Golden Cross directly on top for a complete high altar.",
                    ChatFormatting.GOLD
            ));

    // Orichalcum Armor Set
    public static final DeferredItem<OrichalcumArmorItem> ORICHALCUM_HELMET = ITEMS.register("orichalcum_helmet",
            () -> new OrichalcumArmorItem(ModArmorMaterials.ORICHALCUM, ArmorItem.Type.HELMET,
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<OrichalcumArmorItem> ORICHALCUM_CHESTPLATE = ITEMS.register("orichalcum_chestplate",
            () -> new OrichalcumArmorItem(ModArmorMaterials.ORICHALCUM, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<OrichalcumArmorItem> ORICHALCUM_LEGGINGS = ITEMS.register("orichalcum_leggings",
            () -> new OrichalcumArmorItem(ModArmorMaterials.ORICHALCUM, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<OrichalcumArmorItem> ORICHALCUM_BOOTS = ITEMS.register("orichalcum_boots",
            () -> new OrichalcumArmorItem(ModArmorMaterials.ORICHALCUM, ArmorItem.Type.BOOTS,
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    // Orichalcum Sword (17 total damage = 8.5 hearts)
    public static final DeferredItem<OrichalcumSwordItem> ORICHALCUM_SWORD = ITEMS.register("orichalcum_sword",
            () -> new OrichalcumSwordItem(ORICHALCUM_TIER,
                    new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
                            .fireResistant()
                            .attributes(SwordItem.createAttributes(ORICHALCUM_TIER, 4, -2.2F))));

    // Clarent — Upgraded Royal Sword (1 base + 12 tier + 11 sword = 24 total damage = 12.0 hearts)
    public static final DeferredItem<ClarentItem> CLARENT = ITEMS.register("clarent",
            () -> new ClarentItem(ORICHALCUM_TIER,
                    new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.EPIC)
                            .fireResistant()
                            .attributes(SwordItem.createAttributes(ORICHALCUM_TIER, 11, -2.2F))));
}
