package com.grahambartley.heistcraft.gunsmith;

import java.util.List;

public final class GunModSlots {

  public static final String MUZZLE = "muzzle";
  public static final String OPTIC = "optic";
  public static final String UNDERBARREL = "underbarrel";
  public static final String MAGAZINE = "magazine";
  public static final String BARREL = "barrel";
  public static final String STOCK = "stock";
  public static final String FINISH = "finish";

  public static final List<String> ALL =
      List.of(MUZZLE, OPTIC, UNDERBARREL, MAGAZINE, BARREL, STOCK, FINISH);

  private GunModSlots() {}
}
