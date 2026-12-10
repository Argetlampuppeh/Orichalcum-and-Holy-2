package com.orichalcumarmor.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChurchAltarBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ChurchAltarBlock> CODEC = simpleCodec(ChurchAltarBlock::new);

    public ChurchAltarBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Full 16x16x16 mensa top so a Golden Cross sits flush directly atop the altar
        return Shapes.block();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        double flameY = pos.getY() + 1.54;

        // Twin candlestick positions aligned with the altar model's rear-left and rear-right candles
        double x1 = pos.getX() + 0.16;
        double z1 = pos.getZ() + 0.78;
        double x2 = pos.getX() + 0.84;
        double z2 = pos.getZ() + 0.78;

        if (facing == Direction.SOUTH) {
            z1 = pos.getZ() + 0.22;
            z2 = pos.getZ() + 0.22;
        } else if (facing == Direction.EAST) {
            x1 = pos.getX() + 0.22;
            z1 = pos.getZ() + 0.16;
            x2 = pos.getX() + 0.22;
            z2 = pos.getZ() + 0.84;
        } else if (facing == Direction.WEST) {
            x1 = pos.getX() + 0.78;
            z1 = pos.getZ() + 0.16;
            x2 = pos.getX() + 0.78;
            z2 = pos.getZ() + 0.84;
        }

        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, x1, flameY, z1, 0.0, 0.0, 0.0);
        }
        if (random.nextInt(2) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, x2, flameY, z2, 0.0, 0.0, 0.0);
        }
    }
}
