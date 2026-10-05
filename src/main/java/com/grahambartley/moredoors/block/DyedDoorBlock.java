package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.DyedDoorBlockEntity;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.dye.DoorPainting;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class DyedDoorBlock extends BaseDoorBlock implements BlockEntityProvider {

  public static final MapCodec<DyedDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, DyedDoorBlock::new));

  public DyedDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public DyedDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public MapCodec<? extends DyedDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new DyedDoorBlockEntity(pos, state);
  }

  @Override
  public void applyItem(
      final ServerWorld world, final DoorStructure structure, final ItemStack stack) {
    DoorPainting.paint(world, structure, DoorPainting.dyeOf(stack));
  }

  @Override
  public void onCellsArranged(final ServerWorld world, final DoorStructure structure) {
    DoorPainting.paint(world, structure, DoorPainting.dyeAt(world, structure.origin()));
  }

  @Override
  public ItemStack droppedStack(final BlockView world, final BlockPos pos, final BlockState state) {
    return DoorPainting.withDyeAt(super.droppedStack(world, pos, state), world, pos);
  }
}
