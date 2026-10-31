package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.AutomaticDoorBlockEntity;
import com.grahambartley.moredoors.block.entity.ModBlockEntities;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.structure.AutomaticDoorSensor;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AutomaticDoorBlock extends PartingDoorBlock {

  public static final double HEADER_DEPTH = 3.0 / 16.0;

  public static final MapCodec<AutomaticDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, AutomaticDoorBlock::new));

  public AutomaticDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.AUTOMATIC);
  }

  public AutomaticDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public MapCodec<? extends AutomaticDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected SoundEvent travelSound() {
    return DoorSoundEvents.AUTOMATIC_GLIDE;
  }

  @Override
  public double headDepth() {
    return HEADER_DEPTH;
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return isController(state) ? new AutomaticDoorBlockEntity(pos, state) : null;
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      final World world, final BlockState state, final BlockEntityType<T> type) {
    if (world.isClient() || type != ModBlockEntities.automaticDoor()) {
      return null;
    }
    return (BlockEntityTicker<T>)
        (BlockEntityTicker<AutomaticDoorBlockEntity>) AutomaticDoorSensor::tick;
  }

  @Override
  public boolean setStructureOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    if (!open
        && ServerConfigHolder.current().slidingDoors().opensAutomaticDoorsOnApproach()
        && AutomaticDoorSensor.anyPlayerInRange(world, structure)) {
      return false;
    }
    return super.setStructureOpen(world, structure, open, opener);
  }
}
