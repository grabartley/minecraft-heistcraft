package com.grahambartley.heistcraft.gametest.audit;

public record PlacedPiece(Template template, int turns, int originX, int originY, int originZ) {

  private static final int QUARTERS = 4;

  public int sizeX() {
    return turns % 2 == 0 ? template.sizeX() : template.sizeZ();
  }

  public int sizeZ() {
    return turns % 2 == 0 ? template.sizeZ() : template.sizeX();
  }

  public int maxX() {
    return originX + sizeX() - 1;
  }

  public int maxY() {
    return originY + template.sizeY() - 1;
  }

  public int maxZ() {
    return originZ + sizeZ() - 1;
  }

  public boolean contains(final int x, final int y, final int z) {
    return x >= originX
        && x <= maxX()
        && y >= originY
        && y <= maxY()
        && z >= originZ
        && z <= maxZ();
  }

  public boolean overlaps(final PlacedPiece other) {
    return originX <= other.maxX()
        && other.originX <= maxX()
        && originY <= other.maxY()
        && other.originY <= maxY()
        && originZ <= other.maxZ()
        && other.originZ <= maxZ();
  }

  public int[] world(final int x, final int y, final int z) {
    final int across = template.sizeX() - 1;
    final int deep = template.sizeZ() - 1;
    return switch (Math.floorMod(turns, QUARTERS)) {
      case 0 -> new int[] {originX + x, originY + y, originZ + z};
      case 1 -> new int[] {originX + deep - z, originY + y, originZ + x};
      case 2 -> new int[] {originX + across - x, originY + y, originZ + deep - z};
      default -> new int[] {originX + z, originY + y, originZ + across - x};
    };
  }

  public int[] local(final int x, final int y, final int z) {
    final int across = template.sizeX() - 1;
    final int deep = template.sizeZ() - 1;
    final int dx = x - originX;
    final int dy = y - originY;
    final int dz = z - originZ;
    return switch (Math.floorMod(turns, QUARTERS)) {
      case 0 -> new int[] {dx, dy, dz};
      case 1 -> new int[] {dz, dy, deep - dx};
      case 2 -> new int[] {across - dx, dy, deep - dz};
      default -> new int[] {across - dz, dy, dx};
    };
  }
}
