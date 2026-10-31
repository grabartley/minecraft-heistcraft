package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.camouflage.CamouflageAppearance;
import com.grahambartley.moredoors.camouflage.CamouflageCapture;
import com.grahambartley.moredoors.camouflage.LeafSide;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class CamouflageDoorBlock extends BaseDoorBlock {

  public static final int LEAF_PIXELS = 4;
  public static final double LEAF_THICKNESS = LEAF_PIXELS / 16.0;

  public static final MapCodec<CamouflageDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, CamouflageDoorBlock::new));

  private static final Map<Direction, VoxelShape> LEAVES = leavesBySide();

  public CamouflageDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public CamouflageDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  public static boolean isShut(final BlockState state) {
    return state.getBlock() instanceof CamouflageDoorBlock && !state.get(OPEN);
  }

  private static Map<Direction, VoxelShape> leavesBySide() {
    final Map<Direction, VoxelShape> leaves = new EnumMap<>(Direction.class);
    final double thick = LEAF_PIXELS;
    leaves.put(Direction.NORTH, createCuboidShape(0.0, 0.0, 0.0, 16.0, 16.0, thick));
    leaves.put(Direction.SOUTH, createCuboidShape(0.0, 0.0, 16.0 - thick, 16.0, 16.0, 16.0));
    leaves.put(Direction.WEST, createCuboidShape(0.0, 0.0, 0.0, thick, 16.0, 16.0));
    leaves.put(Direction.EAST, createCuboidShape(16.0 - thick, 0.0, 0.0, 16.0, 16.0, 16.0));
    return leaves;
  }

  @Override
  public MapCodec<? extends CamouflageDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return state.get(OPEN)
        ? LEAVES.get(LeafSide.ofHinge(state.get(FACING), state.get(HINGE)))
        : VoxelShapes.fullCube();
  }

  @Override
  public void onStructurePlaced(final ServerWorld world, final DoorStructure structure) {
    CamouflageCapture.capture(world, structure);
  }

  @Override
  protected void spawnBreakParticles(
      final World world, final PlayerEntity player, final BlockPos pos, final BlockState state) {
    super.spawnBreakParticles(
        world, player, pos, CamouflageAppearance.at(world, pos).orElse(state));
  }

  @Override
  public BlockState getAppearance(
      final BlockState state,
      final BlockRenderView renderView,
      final BlockPos pos,
      final Direction side,
      @Nullable final BlockState sourceState,
      @Nullable final BlockPos sourcePos) {
    return state.get(OPEN) ? state : CamouflageAppearance.at(renderView, pos).orElse(state);
  }
}
