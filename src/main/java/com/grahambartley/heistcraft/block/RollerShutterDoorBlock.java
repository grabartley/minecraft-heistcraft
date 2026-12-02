package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.PanelSoundSet;
import com.grahambartley.heistcraft.structure.SlidingPanel;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.block.BlockSetType;

public class RollerShutterDoorBlock extends RisingDoorBlock {

  public static final int RATTLE_EVERY_TICKS = 3;

  public static final MapCodec<RollerShutterDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), RollerShutterDoorBlock::new);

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
