package com.grahambartley.moredoors.gate;

import com.grahambartley.moredoors.advancement.DoorMilestone;
import com.grahambartley.moredoors.advancement.ModCriteria;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.frame.RefusalFeedback;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class GateLeverPulling {

  public static final float VOLUME = 0.9f;
  public static final float PITCH = 1.0f;

  private GateLeverPulling() {}

  public static void pull(
      final ServerWorld world, final BlockPos lever, final PlayerEntity player) {
    final MoreDoorsConfig config = ServerConfigHolder.current();
    final Optional<BlockPos> gate = GateLeverStates.gateOf(world, lever);
    final boolean loaded = gate.filter(pos -> GateLeverStates.isLoaded(world, pos)).isPresent();
    final Optional<DoorStructure> structure =
        gate.filter(pos -> loaded).flatMap(pos -> GateLeverStates.portcullisAt(world, pos));
    final Optional<RefusalReason> refusal =
        GateLeverPullDecision.refusalFor(
                config.gateLevers().gateLeversEnabled(),
                gate.isPresent(),
                loaded,
                structure.isPresent())
            .or(() -> structure.flatMap(found -> refusalOf(world, found, config)));
    if (refusal.isPresent()) {
      RefusalFeedback.give(player, refusal.get());
      return;
    }
    if (movedThisTick(world, structure.get())) {
      return;
    }
    final boolean raising = !DoorStructureToggle.isOpen(world, structure.get());
    if (!DoorStructureToggle.setOpen(world, structure.get(), raising, player)) {
      RefusalFeedback.give(player, RefusalReason.GATE_LOCKED);
      return;
    }
    SoundPlayer.shared()
        .atBlock(world, lever, SoundCue.block(DoorSoundEvents.GATE_LEVER_PULL, VOLUME, PITCH));
    if (raising) {
      ModCriteria.MILESTONE.trigger(player, DoorMilestone.GATE_RAISED);
    }
  }

  private static Optional<RefusalReason> refusalOf(
      final ServerWorld world, final DoorStructure structure, final MoreDoorsConfig config) {
    return world.getBlockState(structure.origin()).getBlock() instanceof BaseDoorBlock door
        ? door.refusalUnder(config)
        : Optional.empty();
  }

  private static boolean movedThisTick(final ServerWorld world, final DoorStructure structure) {
    return world.getBlockEntity(structure.origin()) instanceof SlidingDoorBlockEntity entity
        && entity.motion().startTick() == world.getTime();
  }
}
