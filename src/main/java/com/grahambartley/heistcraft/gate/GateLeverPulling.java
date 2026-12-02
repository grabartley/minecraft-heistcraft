package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.frame.RefusalFeedback;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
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
    final HeistCraftConfig config = ServerConfigHolder.current();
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
      final ServerWorld world, final DoorStructure structure, final HeistCraftConfig config) {
    return world.getBlockState(structure.origin()).getBlock() instanceof BaseDoorBlock door
        ? door.refusalUnder(config)
        : Optional.empty();
  }

  private static boolean movedThisTick(final ServerWorld world, final DoorStructure structure) {
    return world.getBlockEntity(structure.origin()) instanceof SlidingDoorBlockEntity entity
        && entity.motion().startTick() == world.getTime();
  }
}
