package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.structure.SlidingPanel;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;

public class SlidingDoorBlockEntity extends MovingDoorBlockEntity {

  public SlidingDoorBlockEntity(final BlockPos pos, final BlockState state) {
    this(ModBlockEntities.slidingDoor(), pos, state);
  }

  protected SlidingDoorBlockEntity(
      final BlockEntityType<? extends SlidingDoorBlockEntity> type,
      final BlockPos pos,
      final BlockState state) {
    super(type, pos, state);
  }

  private Optional<SlidingPanel> panel() {
    return structure().map(SlidingPanel::of);
  }

  public double offsetAt(final double tick) {
    return panel().map(found -> found.offset(motion().progressAt(tick))).orElse(0.0);
  }
}
