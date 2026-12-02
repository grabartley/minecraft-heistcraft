package com.grahambartley.heistcraft.gametest.audit;

import java.util.function.Consumer;

public final class AuditGrid {

  private final int minX;
  private final int minY;
  private final int minZ;
  private final int sizeX;
  private final int sizeY;
  private final int sizeZ;
  private final AuditCell[] cells;

  public AuditGrid(
      final int minX,
      final int minY,
      final int minZ,
      final int maxX,
      final int maxY,
      final int maxZ) {
    this.minX = minX;
    this.minY = minY;
    this.minZ = minZ;
    sizeX = maxX - minX + 1;
    sizeY = maxY - minY + 1;
    sizeZ = maxZ - minZ + 1;
    cells = new AuditCell[Math.multiplyExact(Math.multiplyExact(sizeX, sizeY), sizeZ)];
  }

  private AuditGrid(final AuditGrid other) {
    minX = other.minX;
    minY = other.minY;
    minZ = other.minZ;
    sizeX = other.sizeX;
    sizeY = other.sizeY;
    sizeZ = other.sizeZ;
    cells = other.cells.clone();
  }

  public AuditGrid copy() {
    return new AuditGrid(this);
  }

  public int minX() {
    return minX;
  }

  public int minY() {
    return minY;
  }

  public int minZ() {
    return minZ;
  }

  public int maxX() {
    return minX + sizeX - 1;
  }

  public int maxY() {
    return minY + sizeY - 1;
  }

  public int maxZ() {
    return minZ + sizeZ - 1;
  }

  public boolean contains(final int x, final int y, final int z) {
    return x >= minX && y >= minY && z >= minZ && x <= maxX() && y <= maxY() && z <= maxZ();
  }

  int volume() {
    return cells.length;
  }

  int index(final int x, final int y, final int z) {
    return ((x - minX) * sizeZ + (z - minZ)) * sizeY + (y - minY);
  }

  public AuditCell at(final int x, final int y, final int z) {
    if (!contains(x, y, z)) {
      return AuditCell.AIR;
    }
    final AuditCell cell = cells[index(x, y, z)];
    return cell == null ? AuditCell.AIR : cell;
  }

  public boolean isUnset(final int x, final int y, final int z) {
    return contains(x, y, z) && cells[index(x, y, z)] == null;
  }

  public void put(final int x, final int y, final int z, final AuditCell cell) {
    cells[index(x, y, z)] = cell;
  }

  public void forEachCell(final CellVisitor visitor) {
    for (int x = minX; x <= maxX(); x++) {
      for (int z = minZ; z <= maxZ(); z++) {
        for (int y = minY; y <= maxY(); y++) {
          final AuditCell cell = cells[index(x, y, z)];
          if (cell != null) {
            visitor.visit(x, y, z, cell);
          }
        }
      }
    }
  }

  public AuditGrid with(final Consumer<AuditGrid> change) {
    final AuditGrid changed = copy();
    change.accept(changed);
    return changed;
  }

  @FunctionalInterface
  public interface CellVisitor {
    void visit(int x, int y, int z, AuditCell cell);
  }
}
