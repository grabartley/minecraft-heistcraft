package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.structure.DutchDoorParts;
import com.grahambartley.heistcraft.structure.DutchDoorState;
import com.grahambartley.heistcraft.structure.DutchDoorToggle;
import com.grahambartley.heistcraft.structure.LeafBand;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class DutchDoorBlock extends AnimatedLeafDoorBlock {

  public static final EnumProperty<DutchSplit> SPLIT = EnumProperty.of("split", DutchSplit.class);

  public static final MapCodec<DutchDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), DutchDoorBlock::new);

  public DutchDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.DUTCH);
  }

  public DutchDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(SPLIT, DutchSplit.BELOW));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(SPLIT);
  }

  @Override
  public MapCodec<? extends DutchDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public BlockState cellState(
      final BlockState state, final DoorStructure structure, final int column, final int row) {
    return state.with(SPLIT, DutchSplit.forRow(row, structure.height()));
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    if (world instanceof ServerWorld serverWorld
        && DoorStructures.at(serverWorld, pos).isPresent()) {
      return own;
    }
    return super.keptThroughNeighborUpdate(world, pos, updated, own).with(SPLIT, own.get(SPLIT));
  }

  @Override
  public List<LeafBand> bands(final DoorStructure structure) {
    return DutchDoorParts.bands(structure.height());
  }

  @Override
  public boolean setStructureOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    return DutchDoorToggle.moveTo(
        world, structure, open ? DutchDoorState.OPEN : DutchDoorState.CLOSED, opener);
  }

  @Override
  public void setOpen(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open) {
    if (!(world instanceof ServerWorld serverWorld)) {
      return;
    }
    DoorStructures.at(serverWorld, pos)
        .ifPresentOrElse(
            structure -> {
              if (OneBurstOneToggle.claims(structure.origin())) {
                setStructureOpen(serverWorld, structure, open, entity);
              }
            },
            () -> super.setOpen(entity, world, state, pos, open));
  }
}
