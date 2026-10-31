package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.gate.GateLeverStates;
import com.grahambartley.moredoors.sound.ModSounds;
import com.grahambartley.moredoors.sound.PanelSoundSet;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public class PortcullisDoorBlock extends RisingDoorBlock {

  public static final int CHAIN_EVERY_TICKS = 8;

  public static final MapCodec<PortcullisDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, PortcullisDoorBlock::new));

  public PortcullisDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public PortcullisDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  public static boolean passesThrough(final ShapeContext context) {
    return context instanceof EntityShapeContext entityContext
        && entityContext.getEntity() instanceof ProjectileEntity;
  }

  @Override
  public MapCodec<? extends PortcullisDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public Optional<PanelSoundSet> panelSounds() {
    return Optional.of(
        new PanelSoundSet(
            ModSounds.portcullisChain(),
            CHAIN_EVERY_TICKS,
            ModSounds.portcullisSlam(),
            ModSounds.portcullisCatch()));
  }

  @Override
  public void onHeading(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    GateLeverStates.follow(world, structure.origin(), open);
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return passesThrough(context)
        ? VoxelShapes.empty()
        : super.getCollisionShape(state, world, pos, context);
  }
}
