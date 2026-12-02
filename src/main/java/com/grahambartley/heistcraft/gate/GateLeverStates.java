package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;

public final class GateLeverStates {

  private GateLeverStates() {}

  public static void install(final ServerWorld world, final BlockPos lever, final BlockPos gate) {
    if (world.getBlockEntity(lever) instanceof GateLeverBlockEntity entity) {
      entity.link(gate);
      GateLeverLinks.of(world).link(gate, lever);
      settle(world, lever);
    }
  }

  public static void forget(final ServerWorld world, final BlockPos lever) {
    gateOf(world, lever).ifPresent(gate -> GateLeverLinks.of(world).unlink(gate, lever));
  }

  public static void follow(final ServerWorld world, final BlockPos gate, final boolean raised) {
    for (final BlockPos lever : GateLeverLinks.of(world).leversOf(gate)) {
      if (isLoaded(world, lever)) {
        show(world, lever, raised);
      }
    }
  }

  public static void settle(final ServerWorld world, final BlockPos lever) {
    gateOf(world, lever)
        .filter(gate -> isLoaded(world, gate))
        .flatMap(gate -> portcullisAt(world, gate))
        .ifPresent(gate -> show(world, lever, DoorStructureToggle.isOpen(world, gate)));
  }

  public static void settleLeversOf(final ServerWorld world, final BlockPos gate) {
    GateLeverLinks.of(world).leversOf(gate).stream()
        .filter(lever -> isLoaded(world, lever))
        .forEach(lever -> settle(world, lever));
  }

  public static Optional<BlockPos> gateOf(final ServerWorld world, final BlockPos lever) {
    return world.getBlockEntity(lever) instanceof GateLeverBlockEntity entity
        ? entity.gate()
        : Optional.empty();
  }

  public static Optional<DoorStructure> portcullisAt(final ServerWorld world, final BlockPos gate) {
    return world.getBlockState(gate).getBlock() instanceof PortcullisDoorBlock
        ? DoorStructures.at(world, gate)
        : Optional.empty();
  }

  public static boolean isLoaded(final ServerWorld world, final BlockPos pos) {
    return world
        .getChunkManager()
        .isChunkLoaded(
            ChunkSectionPos.getSectionCoord(pos.getX()),
            ChunkSectionPos.getSectionCoord(pos.getZ()));
  }

  private static void show(final ServerWorld world, final BlockPos lever, final boolean raised) {
    final BlockState state = world.getBlockState(lever);
    if (state.getBlock() instanceof GateLeverBlock && state.get(GateLeverBlock.RAISED) != raised) {
      world.setBlockState(lever, state.with(GateLeverBlock.RAISED, raised), Block.NOTIFY_ALL);
    }
  }
}
