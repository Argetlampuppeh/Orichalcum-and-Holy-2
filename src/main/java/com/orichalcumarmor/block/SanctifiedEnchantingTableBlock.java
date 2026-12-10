package com.orichalcumarmor.block;

import com.orichalcumarmor.menu.SanctifiedEnchantingMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SanctifiedEnchantingTableBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);
    private static final Component TITLE = Component.translatable("container.orichalcumarmor.sanctified_enchanting");

    public SanctifiedEnchantingTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        MenuProvider provider = new SimpleMenuProvider(
                (containerId, playerInventory, p) -> new SanctifiedEnchantingMenu(
                        containerId, playerInventory, ContainerLevelAccess.create(level, pos)),
                TITLE
        );
        player.openMenu(provider);
        return InteractionResult.CONSUME;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2) == 0) {
            double rx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.4;
            double ry = pos.getY() + 1.1 + random.nextDouble() * 0.5;
            double rz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.4;
            level.addParticle(ParticleTypes.ENCHANT, rx, ry, rz,
                    (pos.getX() + 0.5 - rx) * 0.4, -0.25, (pos.getZ() + 0.5 - rz) * 0.4);
        }
    }
}
