package com.grahambartley.heistcraft.config;

public record CamouflageConfig(boolean hidesLock, boolean pickByHand, boolean copiesTinted) {

  public static final boolean DEFAULT_HIDES_LOCK = true;
  public static final boolean DEFAULT_PICK_BY_HAND = true;
  public static final boolean DEFAULT_COPIES_TINTED = true;

  public static final CamouflageConfig DEFAULT =
      new CamouflageConfig(DEFAULT_HIDES_LOCK, DEFAULT_PICK_BY_HAND, DEFAULT_COPIES_TINTED);

  public CamouflageConfig withHidesLock(final boolean updated) {
    return new CamouflageConfig(updated, pickByHand, copiesTinted);
  }

  public CamouflageConfig withPickByHand(final boolean updated) {
    return new CamouflageConfig(hidesLock, updated, copiesTinted);
  }

  public CamouflageConfig withCopiesTinted(final boolean updated) {
    return new CamouflageConfig(hidesLock, pickByHand, updated);
  }
}
