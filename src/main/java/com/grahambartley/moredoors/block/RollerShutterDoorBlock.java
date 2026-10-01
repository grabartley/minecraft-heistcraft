package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.sound.ModSounds;
import com.grahambartley.moredoors.sound.PanelSoundSet;
import com.grahambartley.moredoors.structure.SlidingPanel;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;

public class RollerShutterDoorBlock extends RisingDoorBlock {

  public static final int RATTLE_EVERY_TICKS = 3;

  public static final MapCodec<RollerShutterDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, RollerShutterDoorBlock::new));

  public RollerShutterDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public RollerShutterDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public MapCodec<? extends RollerShutterDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public Optional<PanelSoundSet> panelSounds() {
    return Optional.of(
        new PanelSoundSet(
            ModSounds.shutterRattle(),
            RATTLE_EVERY_TICKS,
            ModSounds.shutterShut(),
            ModSounds.shutterStow()));
  }

  @Override
  public double headDepth() {
    return SlidingPanel.EDGE_LEFT_SHOWING;
  }
}
