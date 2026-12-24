package com.tsuo1951.simpleplatformbuilder.builder;

import com.tsuo1951.simpleplatformbuilder.builder.PlatformBuildTask.Result;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;

public final class BuildPass implements PlatformBuildTask.Target {
    private final ServerLevel level;
    private final BlockPos origin;
    private final AdjacentMaterials.Source main, edge;

    public BuildPass(ServerLevel level, BlockPos origin, Item floor, Item border, Direction facing) {
        this.level = level;
        this.origin = origin;

        AdjacentMaterials materials = new AdjacentMaterials(level, origin);

        main = materials.source(floor);
        edge = border == Items.AIR || border == floor
                ? main : materials.source(border);
    }

    @Override
    public Result visit(int dx, int dz, boolean perimeter) {
        BlockPos pos = origin.offset(dx, 0, dz);

        if (!level.getWorldBorder().isWithinBounds(pos)
                || level.isOutsideBuildHeight(pos)) {
            return Result.OUTSIDE;
        }

        if (!level.hasChunksAt(pos.offset(-1, 0, -1),
                pos.offset(1, 0, 1))) {
            return Result.CHUNK;
        }

        if (!level.isEmptyBlock(pos)) {
            return Result.OCCUPIED;
        }

        if (!level.isUnobstructed(null, Shapes.create(new AABB(pos)))) {
            return Result.ENTITY;
        }

        AdjacentMaterials.Source source = perimeter ? edge : main;
        ItemStack payment = source.take(level, origin);

        if (payment.isEmpty()) {
            return source == main ? Result.NEED_MAIN : Result.NEED_EDGE;
        }

        boolean committed = false;

        try {
            if (!(payment.getItem() instanceof BlockItem blockItem)) {
                return Result.DENIED;
            }

            BlockState state = blockItem.getBlock().defaultBlockState();

            if (!state.canSurvive(level, pos)) {
                return Result.DENIED;
            }

            committed = level.setBlock(pos, state, Block.UPDATE_ALL);

            return committed ? Result.PLACED : Result.DENIED;
        } finally {
            if (!committed) {
                source.refund(level, origin, payment);
            }
        }
    }
}
