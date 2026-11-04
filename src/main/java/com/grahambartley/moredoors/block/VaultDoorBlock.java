package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.TravelChange;
import com.grahambartley.moredoors.sound.VaultTravelSounds;
import com.grahambartley.moredoors.structure.DoorHinges;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.LeafSweeps;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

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
    final DoorColumn column = state.get(COLUMN);
    return state.get(SEGMENT) == DoorSegment.BOTTOM
        && (column == DoorColumn.ONLY || column == DoorColumn.FIRST)
        && state.get(HINGE) == DoorHinges.hingedAtFirstColumn(state.get(FACING));
  }

  @Override
  public MapCodec<? extends VaultDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    if (!state.get(MOVING)) {
      return super.getOutlineShape(state, world, pos, context);
    }
    return VoxelShapes.union(
        super.getOutlineShape(state.with(OPEN, false), world, pos, context),
        super.getOutlineShape(state.with(OPEN, true), world, pos, context));
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    return super.keptThroughNeighborUpdate(world, pos, updated, own).with(MOVING, own.get(MOVING));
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
  public SoundCue travel() {
    return VaultTravelSounds.turn();
  }

  @Override
  public int travelEveryTicks() {
    return VaultTravelSounds.TURN_EVERY_TICKS;
  }

  @Override
  public int swingTicksIn(final ServerWorld world, final DoorStructure structure) {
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
