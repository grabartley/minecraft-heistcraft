package com.grahambartley.moredoors.vault.site;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class VaultExits {

  public static final int CLEAR_ACROSS = 2;
  public static final int CLEAR_ABOVE = 4;
  private static final int CLEAR_BELOW = 1;

  private VaultExits() {}

  public static boolean keptClear(final VaultSite site, final BlockPos pos) {
    return anchors(site).anyMatch(anchor -> isBeside(anchor, pos));
  }

  public static BlockPos wayOutOf(final VaultSite site, final BlockBox ward) {
    return nearest(site.fixtures(VaultFixture.SEALED_DOOR), ward.getCenter())
        .orElse(site.entrance());
  }

  private static Optional<BlockPos> nearest(final List<BlockPos> doors, final BlockPos target) {
    return doors.stream().min(Comparator.comparingDouble(door -> door.getSquaredDistance(target)));
  }

  private static Stream<BlockPos> anchors(final VaultSite site) {
    return Stream.concat(
        Stream.concat(
            site.fixtures(VaultFixture.SEALED_DOOR).stream(),
            site.fixtures(VaultFixture.WAY_OUT).stream()),
        Stream.of(site.entrance()));
  }

  private static boolean isBeside(final BlockPos anchor, final BlockPos pos) {
    final int rise = pos.getY() - anchor.getY();
    return Math.abs(pos.getX() - anchor.getX()) <= CLEAR_ACROSS
        && Math.abs(pos.getZ() - anchor.getZ()) <= CLEAR_ACROSS
        && rise >= -CLEAR_BELOW
        && rise <= CLEAR_ABOVE;
  }
}
