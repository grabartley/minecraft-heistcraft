package com.grahambartley.moredoors.structure;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public record SwingCell(BlockPos drawnAt, BlockPos livePos, BlockState state) {}
