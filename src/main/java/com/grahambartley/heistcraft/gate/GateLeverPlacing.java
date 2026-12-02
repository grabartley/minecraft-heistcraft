package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.frame.RefusalReason;
import java.util.List;
import java.util.Optional;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;

public final class GateLeverPlacing {

  private GateLeverPlacing() {}

  public static Optional<RefusalReason> refusalFor(
      final Optional<GlobalPos> link,
      final RegistryKey<World> here,
      final BlockPos lever,
      final List<BlockPos> gateCells,
      final int range) {
    if (link.isEmpty()) {
      return Optional.of(RefusalReason.GATE_LEVER_UNLINKED);
    }
    if (!link.get().dimension().equals(here)) {
      return Optional.of(RefusalReason.GATE_LEVER_TOO_FAR);
    }
    if (gateCells.isEmpty()) {
      return Optional.of(RefusalReason.GATE_MISSING);
    }
    return reaches(lever, gateCells, range)
        ? Optional.empty()
        : Optional.of(RefusalReason.GATE_LEVER_TOO_FAR);
  }

  static boolean reaches(final BlockPos lever, final List<BlockPos> gateCells, final int range) {
    final double limit = (double) range * range;
    return gateCells.stream().anyMatch(cell -> lever.getSquaredDistance(cell) <= limit);
  }
}
