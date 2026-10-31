package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.DyedDoorBlockEntity;
import com.grahambartley.moredoors.block.entity.DyedSlidingDoorBlockEntity;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.dye.DoorPainting;
import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class CurtainDoorBlock extends PartingDoorBlock {

  public static final double ROD_DEPTH = 1.0 / 16.0;

  public static final MapCodec<CurtainDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, CurtainDoorBlock::new));

  public CurtainDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public CurtainDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public MapCodec<? extends CurtainDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected SoundEvent travelSound() {
    return DoorSoundEvents.CURTAIN_DRAW;
  }

  @Override
  public double headDepth() {
    return ROD_DEPTH;
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return isController(state)
        ? new DyedSlidingDoorBlockEntity(pos, state)
        : new DyedDoorBlockEntity(pos, state);
  }

  @Override
  public void applyItem(
      final ServerWorld world, final DoorStructure structure, final ItemStack stack) {
    DoorPainting.paint(world, structure, DoorPainting.dyeOf(stack));
  }

  @Override
  public ItemStack droppedStack(final BlockView world, final BlockPos pos, final BlockState state) {
    return DoorPainting.withDyeAt(super.droppedStack(world, pos, state), world, pos);
  }
}
