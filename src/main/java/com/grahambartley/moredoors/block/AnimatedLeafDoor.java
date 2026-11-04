package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.TravelChange;
import com.grahambartley.moredoors.structure.DoorStructure;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;

public interface AnimatedLeafDoor extends StructureBlock {

  BooleanProperty MOVING = BooleanProperty.of("moving");

  int SWING_TICKS = 40;

  Optional<RefusalReason> refusalToHeadFor(
      ServerWorld world, DoorStructure structure, boolean open);

  boolean isHeldByItsLock(boolean open);

  Optional<SoundCue> landing(boolean open);

  SoundCue travel();

  int travelEveryTicks();

  default int swingTicks() {
    return SWING_TICKS;
  }

  default int swingTicksIn(final ServerWorld world) {
    return swingTicks();
  }

  default int swingTicksIn(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    return swingTicksIn(world);
  }

  default Optional<SoundCue> travelAt(final double progress) {
    return Optional.of(travel());
  }

  default TravelChange travelBetween(final double before, final double now) {
    return TravelChange.NONE;
  }

  default List<SoundCue> travelAll() {
    return List.of();
  }

  default BlockState swungCell(final BlockState cell) {
    return cell.with(Properties.OPEN, true);
  }

  default BlockState placedAt(final ServerWorld world, final BlockPos pos, final BlockState cell) {
    return cell;
  }
}
