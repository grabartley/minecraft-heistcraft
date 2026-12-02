package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.TravelChange;
import com.grahambartley.heistcraft.sound.VaultTravelSounds;
import com.grahambartley.heistcraft.structure.DoorHinges;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.LeafBand;
import com.grahambartley.heistcraft.structure.LeafSweeps;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;

public class VaultDoorBlock extends AnimatedLeafDoorBlock {

  public static final MapCodec<VaultDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), VaultDoorBlock::new);

  public VaultDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public VaultDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public boolean isController(final BlockState state) {
    return super.isController(state)
        && state.get(HINGE) == DoorHinges.hingedAtFirstColumn(state.get(FACING));
  }

  @Override
  public MapCodec<? extends VaultDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public Optional<RefusalReason> refusalToHeadFor(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    final boolean roomy =
        open
            ? DoorStructureToggle.hasRoomToSwing(world, structure)
            : DoorStructureToggle.isDoorwayClear(world, structure);
    if (!roomy) {
      return Optional.of(open ? RefusalReason.NO_ROOM_TO_SWING : RefusalReason.DOORWAY_OBSTRUCTED);
    }
    final int leaves = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < leaves; leaf++) {
      if (!LeafSweeps.isClear(world, LeafSweeps.swing(structure, leaf))) {
        return Optional.of(RefusalReason.SOMEONE_IN_THE_WAY);
      }
    }
    return Optional.empty();
  }

  @Override
  public boolean isHeldByItsLock(final boolean open) {
    return open;
  }

  @Override
  public Optional<SoundCue> landing(final boolean open) {
    return Optional.of(VaultTravelSounds.landing(open));
  }

  @Override
  public int travelEveryTicks() {
    return VaultTravelSounds.TURN_EVERY_TICKS;
  }

  @Override
  public double shownAt(final double progress) {
    return VaultSwing.leafAt(progress);
  }

  @Override
  public int swingTicksIn(
      final ServerWorld world, final DoorStructure structure, final LeafBand band) {
    return VaultSwing.ticksFor(ServerConfigHolder.current().builtInLocks().vaultDoorSeconds());
  }

  @Override
  public Optional<SoundCue> travelAt(final double progress) {
    return VaultTravelSounds.at(progress);
  }

  @Override
  public TravelChange travelBetween(final double before, final double now) {
    return VaultTravelSounds.between(before, now);
  }

  @Override
  public List<SoundCue> travelAll() {
    return VaultTravelSounds.all();
  }
}
