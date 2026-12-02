package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.block.VaultSwing;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.TravelChange;
import com.grahambartley.heistcraft.sound.VaultTravelSounds;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.LeafBand;
import com.grahambartley.heistcraft.structure.LeafSweeps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockSetType;
import net.minecraft.server.world.ServerWorld;

public class VaultHatchBlock extends HatchBlock {

  public static final MapCodec<VaultHatchBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(VaultHatchBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, VaultHatchBlock::new));

  public VaultHatchBlock(final BlockSetType blockSetType, final Settings settings) {
    super(blockSetType, settings);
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
