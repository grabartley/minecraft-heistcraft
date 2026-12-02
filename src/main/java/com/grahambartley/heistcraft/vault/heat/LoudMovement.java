package com.grahambartley.heistcraft.vault.heat;

public final class LoudMovement {

  private LoudMovement() {}

  public static boolean isLoud(
      final boolean sprinting,
      final boolean onGround,
      final boolean softUnderfoot,
      final boolean masked) {
    return sprinting && onGround && !softUnderfoot && !masked;
  }
}
