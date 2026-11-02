package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.VaultSwing;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.TravelChange;
import com.grahambartley.moredoors.sound.VaultTravelSounds;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.LeafSweeps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;

public class VaultHatchBlock extends HatchBlock {

  private static final int TRAVEL_EVERY_TICKS = 12;

  public static final MapCodec<VaultHatchBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(VaultHatchBlock::getBlockSetType),
                      Codec.INT.fieldOf("swing_ticks").forGetter(VaultHatchBlock::swingTicks),
                      createSettingsCodec())
                  .apply(instance, VaultHatchBlock::new));

  public VaultHatchBlock(
      final BlockSetType blockSetType, final int swingTicks, final Settings settings) {
    super(blockSetType, swingTicks, settings);
  }

  @Override
  public MapCodec<? extends VaultHatchBlock> getCodec() {
    return CODEC;
  }

  @Override
  public Optional<RefusalReason> refusalToHeadFor(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    final Optional<RefusalReason> refusal = super.refusalToHeadFor(world, structure, open);
    if (refusal.isPresent()) {
      return refusal;
    }
    final int leaves = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < leaves; leaf++) {
      if (!LeafSweeps.isClear(world, LeafSweeps.hatchSwing(structure, leaf))) {
        return Optional.of(RefusalReason.SOMEONE_IN_THE_WAY);
      }
    }
    return Optional.empty();
  }

  @Override
  public Optional<SoundCue> landing(final boolean open) {
    return Optional.of(
        open
            ? SoundCue.block(DoorSoundEvents.VAULT_SEAT, 1.0f, 1.0f)
            : SoundCue.block(
                SoundEvents.BLOCK_IRON_DOOR_CLOSE, 1.0f, VaultDoorBlock.LANDING_PITCH));
  }

  @Override
  public SoundCue travel() {
    return SoundCue.block(DoorSoundEvents.VAULT_TURN, 1.0f, 1.0f);
  }

  @Override
  public int travelEveryTicks() {
    return TRAVEL_EVERY_TICKS;
  }

  @Override
  public int swingTicksIn(final ServerWorld world) {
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
