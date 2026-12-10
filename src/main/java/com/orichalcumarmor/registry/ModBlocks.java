package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.block.ChurchAltarBlock;
import com.orichalcumarmor.block.GoldenCrossBlock;
import com.orichalcumarmor.block.PureGoldBlock;
import com.orichalcumarmor.block.SanctifiedEnchantingTableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(OrichalcumMod.MOD_ID);

    public static final DeferredBlock<Block> CONDENSED_GOLD_BLOCK = BLOCKS.register("condensed_gold_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(8.0F, 18.0F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 4)));

    public static final DeferredBlock<PureGoldBlock> PURE_GOLD_BLOCK = BLOCKS.register("pure_gold_block",
            () -> new PureGoldBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(15.0F, 1200.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 11)));

    public static final DeferredBlock<GoldenCrossBlock> GOLDEN_CROSS = BLOCKS.register("golden_cross",
            () -> new GoldenCrossBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(10.0F, 1200.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 12)));

    public static final DeferredBlock<SanctifiedEnchantingTableBlock> SANCTIFIED_ENCHANTING_TABLE =
            BLOCKS.register("sanctified_enchanting_table",
                    () -> new SanctifiedEnchantingTableBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_RED)
                            .requiresCorrectToolForDrops()
                            .strength(10.0F, 1200.0F)
                            .sound(SoundType.STONE)
                            .noOcclusion()
                            .lightLevel(state -> 10)));

    public static final DeferredBlock<ChurchAltarBlock> CHURCH_ALTAR = BLOCKS.register("church_altar",
            () -> new ChurchAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .requiresCorrectToolForDrops()
                    .strength(6.0F, 1200.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .lightLevel(state -> 14)));
}
