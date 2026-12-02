package com.grahambartley.heistcraft.client.render.siren;

public final class SirenTint {

  public static final int BRIGHTEST_BLOCK_LIGHT = 15;
  public static final double GREEN_AND_BLUE_LOST = 0.8;
  public static final double RED_GAINED = 0.15;

  private SirenTint() {}

  public static int tinted(final int abgr, final int blockLight, final double strength) {
    final double reach = strength * blockLight / BRIGHTEST_BLOCK_LIGHT;
    final int alpha = abgr >>> 24;
    final int blue = (int) (((abgr >> 16) & 0xFF) * (1.0 - reach * GREEN_AND_BLUE_LOST));
    final int green = (int) (((abgr >> 8) & 0xFF) * (1.0 - reach * GREEN_AND_BLUE_LOST));
    final int red = (int) Math.min(255.0, (abgr & 0xFF) * (1.0 + reach * RED_GAINED));
    return alpha << 24 | blue << 16 | green << 8 | red;
  }
}
