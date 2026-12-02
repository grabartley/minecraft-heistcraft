package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

final class GatehouseGrid {

  static final int W = 37;
  static final int H = TreasuryLayout.CEILING - TreasuryLayout.START_Y;
  static final int D = 31;
  static final int DECK = y(8);
  static final int ROOF = y(22);
  static final int HX0 = x(2);
  static final int HX1 = x(26);
  static final int HZ0 = z(1);
  static final int HZ1 = z(25);

  private GatehouseGrid() {}

  static int x(final int x) {
    return x + 4;
  }

  static int y(final int y) {
    return y + 6;
  }

  static int z(final int z) {
    return z + 4;
  }
}
