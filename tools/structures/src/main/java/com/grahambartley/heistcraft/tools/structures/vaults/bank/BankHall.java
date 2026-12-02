package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class BankHall {

  static final int W = 35;
  static final int H = 26;
  static final int D = 31;

  private BankHall() {}

  static Template build(final String biome, final String variant) {
    final BankPalette p = BankPalette.BIOMES.get(biome);
    final Template t = new Template("vault/bank/" + biome + "/hall_" + variant, W, H, D);
    HallShell.build(t, p);
    Portico.build(t, p, variant);
    TellerLine.build(t, p);
    HallFloor.bellsAndLights(t);
    HallFloor.shafts(t);
    HallFloor.markers(t);
    HallFloor.lobby(t, p);
    HallFloor.roofHatch(t, p);
    BackOfHouse.build(t, p, variant);
    t.jigsaw(
        10,
        0,
        7,
        "down",
        "bank_hall",
        "bank_level_top",
        NAMESPACE + "vault/bank/level_gold",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    Approach.cut(t);
    t.clearFrom(3);
    return t;
  }
}
