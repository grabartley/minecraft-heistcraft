package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.animation.DoorTravelTime;
import com.grahambartley.moredoors.animation.MotionClip;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.TravelChange;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.LeafBand;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;

public interface AnimatedLeafDoor extends StructureBlock {

  BooleanProperty MOVING = BooleanProperty.of("moving");

  Optional<RefusalReason> refusalToHeadFor(
      ServerWorld world, DoorStructure structure, boolean open);

  boolean isHeldByItsLock(boolean open);

  Optional<SoundCue> landing(boolean open);

  default int travelEveryTicks() {
    return 0;
  }

  MotionClip clip();

  default int swingTicksIn(
      final ServerWorld world, final DoorStructure structure, final LeafBand band) {
    return DoorTravelTime.ticks(clip(), structure, band);
  }

  default double shownAt(final double progress) {
    return clip().fractionAt(progress);
  }

  default List<LeafBand> bands(final DoorStructure structure) {
    return List.of(LeafBand.whole(structure));
  }

  default Optional<SoundCue> travelAt(final double progress) {
    return Optional.empty();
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
