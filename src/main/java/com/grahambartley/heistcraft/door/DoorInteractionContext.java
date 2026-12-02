package com.grahambartley.heistcraft.door;

import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public record DoorInteractionContext(
    World world, BlockPos pos, BlockState state, PlayerEntity player, BlockHitResult hit) {}
