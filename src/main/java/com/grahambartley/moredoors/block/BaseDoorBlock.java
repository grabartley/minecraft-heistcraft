package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BaseDoorBlock extends DoorBlock {

  public static final MapCodec<BaseDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, BaseDoorBlock::new));

  private final DoorInteractionPipeline interactionPipeline;

  public BaseDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public BaseDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings);
    this.interactionPipeline = interactionPipeline;
  }

  @Override
  public MapCodec<? extends BaseDoorBlock> getCodec() {
    return CODEC;
  }

  public DoorInteractionPipeline getInteractionPipeline() {
    return interactionPipeline;
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    return interactionPipeline.resolve(new DoorInteractionContext(world, pos, state, player, hit));
  }
}
