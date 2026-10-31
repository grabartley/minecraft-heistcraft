package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.sound.PanelSoundSet;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import com.grahambartley.moredoors.structure.SlidingDoorLayout;
import com.grahambartley.moredoors.structure.SlidingDoorToggle;
import com.grahambartley.moredoors.structure.SlidingPanel;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class SlidingDoorBlock extends BaseDoorBlock implements BlockEntityProvider {

  private static final int TRAVEL_EVERY_TICKS = 8;

  public static final IntProperty COVER = IntProperty.of("cover", 0, SlidingPanel.FULL_COVER);

  public static final MapCodec<SlidingDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, SlidingDoorBlock::new));

  public SlidingDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public SlidingDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(COVER, SlidingPanel.FULL_COVER));
  }

  public static boolean isController(final BlockState state) {
    final DoorColumn column = state.get(COLUMN);
    return state.get(SEGMENT) == DoorSegment.BOTTOM
        && (column == DoorColumn.ONLY || column == DoorColumn.FIRST);
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(COVER);
  }

  @Override
  public MapCodec<? extends SlidingDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return panelShape(world, pos, state);
  }

  public VoxelShape panelShape(final BlockView world, final BlockPos pos, final BlockState state) {
    return SlidingPanelShapes.shapeFor(
        state.get(FACING), pocketOf(state), state.get(SlidingDoorBlock.COVER));
  }

  public double headDepth() {
    return 0.0;
  }

  public Optional<PanelSoundSet> panelSounds() {
    return Optional.of(
        new PanelSoundSet(
            travelSound(),
            TRAVEL_EVERY_TICKS,
            getBlockSetType().doorClose(),
            getBlockSetType().doorOpen()));
  }

  protected SoundEvent travelSound() {
    return DoorSoundEvents.SHOJI_SLIDE;
  }

  @Override
  public boolean soundsItsOwnMovement() {
    return panelSounds().isPresent();
  }

  public Direction pocketOf(final BlockState state) {
    return SlidingPockets.pocketDirection(state);
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return isController(state) ? new SlidingDoorBlockEntity(pos, state) : null;
  }

  @Override
  public DoorStructure planStructure(
      final ServerWorld world,
      final Opening opening,
      final boolean splitting,
      final BlockPos clicked) {
    return SlidingDoorLayout.plan(world, opening, clicked);
  }

  @Override
  public void onStructurePlaced(final ServerWorld world, final DoorStructure structure) {
    if (world.getBlockEntity(structure.origin()) instanceof SlidingDoorBlockEntity entity) {
      entity.install(structure);
    }
  }

  @Override
  public boolean setStructureOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    return SlidingDoorToggle.setOpen(world, structure, open, opener);
  }

  @Override
  public Optional<RefusalReason> refusalUnder(final MoreDoorsConfig config) {
    return config.slidingDoors().slidingDoorsEnabled()
        ? Optional.empty()
        : Optional.of(RefusalReason.SLIDING_DOORS_DISABLED);
  }

  @Override
  public void setOpen(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open) {
    if (world instanceof ServerWorld serverWorld) {
      DoorStructures.at(serverWorld, pos)
          .filter(structure -> OneBurstOneToggle.claims(structure.origin()))
          .ifPresent(structure -> SlidingDoorToggle.setOpen(serverWorld, structure, open, entity));
    }
  }

  @Override
  protected BlockState getStateForNeighborUpdate(
      final BlockState state,
      final Direction direction,
      final BlockState neighborState,
      final WorldAccess world,
      final BlockPos pos,
      final BlockPos neighborPos) {
    final BlockState updated =
        super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    return updated.isOf(this) ? updated.with(COVER, state.get(COVER)) : updated;
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    DoorStructures.at(world, pos)
        .ifPresent(structure -> SlidingDoorToggle.advance(world, structure));
  }
}
