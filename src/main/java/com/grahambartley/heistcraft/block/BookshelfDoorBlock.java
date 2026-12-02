package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public class BookshelfDoorBlock extends AnimatedLeafDoorBlock {

  public static final MapCodec<BookshelfDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), BookshelfDoorBlock::new);

  public BookshelfDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public BookshelfDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public MapCodec<? extends BookshelfDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected VoxelShape restingShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return state.get(OPEN)
        ? super.restingShape(state, world, pos, context)
        : VoxelShapes.fullCube();
  }
}
