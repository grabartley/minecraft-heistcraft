package com.grahambartley.heistcraft.locksmith;

public final class LocksmithShopRule {

  private LocksmithShopRule() {}

  public static boolean mayPlace(
      final boolean locksmithEnabled, final boolean shopsEnabled, final boolean alreadyPlaced) {
    return locksmithEnabled && shopsEnabled && !alreadyPlaced;
  }
}
