package com.grahambartley.heistcraft.vault.kit;

import java.util.Optional;

public final class SurveySearch {

  private final int originX;
  private final int originZ;
  private final int regionSize;
  private final int rings;
  private int ring;
  private int stepsInRing;
  private Chunk best;

  public SurveySearch(
      final int originChunkX, final int originChunkZ, final int regionSize, final int rings) {
    if (regionSize < 1) {
      throw new IllegalArgumentException("A search needs a region to walk: " + regionSize);
    }
    this.originX = originChunkX;
    this.originZ = originChunkZ;
    this.regionSize = regionSize;
    this.rings = rings;
  }

  public Optional<Region> next() {
    if (isOver()) {
      return Optional.empty();
    }
    final Region region = regionAt(ring, stepsInRing);
    stepsInRing++;
    if (stepsInRing >= stepsIn(ring)) {
      ring++;
      stepsInRing = 0;
    }
    return Optional.of(region);
  }

  public void found(final Chunk chunk) {
    if (best == null || distanceTo(chunk) < distanceTo(best)) {
      best = chunk;
    }
  }

  public Optional<Chunk> best() {
    return Optional.ofNullable(best);
  }

  public boolean isOver() {
    return ring > rings || (best != null && nothingNearerLeft());
  }

  private boolean nothingNearerLeft() {
    final long nearestLeft = Math.max(ring - 1, 0) * (long) regionSize;
    return nearestLeft * nearestLeft > distanceTo(best);
  }

  private long distanceTo(final Chunk chunk) {
    final long acrossX = chunk.x() - (long) originX;
    final long acrossZ = chunk.z() - (long) originZ;
    return acrossX * acrossX + acrossZ * acrossZ;
  }

  private static int stepsIn(final int ring) {
    return ring == 0 ? 1 : ring * 8;
  }

  private Region regionAt(final int around, final int step) {
    final int centreX = Math.floorDiv(originX, regionSize);
    final int centreZ = Math.floorDiv(originZ, regionSize);
    if (around == 0) {
      return new Region(centreX, centreZ);
    }
    final int side = around * 2;
    final int along = step % side;
    return switch (step / side) {
      case 0 -> new Region(centreX - around + along, centreZ - around);
      case 1 -> new Region(centreX + around, centreZ - around + along);
      case 2 -> new Region(centreX + around - along, centreZ + around);
      default -> new Region(centreX - around, centreZ + around - along);
    };
  }

  public record Region(int x, int z) {}

  public record Chunk(int x, int z) {}
}
