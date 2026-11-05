package com.grahambartley.moredoors.tools.structures.vaults.treasury;

import static com.grahambartley.moredoors.tools.structures.template.BlockState.of;

import com.grahambartley.moredoors.tools.structures.template.Template;

final class ThroneOfLedgers {

  private static final String CHISELED = "chiseled_polished_blackstone";

  private ThroneOfLedgers() {}

  static void build(final Template t) {
    for (final int x : new int[] {12, 20}) {
      t.fill(x, 10, 30, x, 12, 30, of("polished_basalt", "axis", "y"));
      t.set(x, 13, 30, "gilded_blackstone");
    }
    for (final int x : new int[] {15, 17}) {
      t.fill(x, 10, 30, x, 12, 31, CHISELED);
    }
    for (final int x : new int[] {14, 18}) {
      t.fill(x, 10, 29, x, 11, 31, CHISELED);
      for (final int z : new int[] {29, 30, 31}) {
        t.decor(x, 12, z, "ledger_stack", "north");
      }
    }
    t.set(16, 12, 30, of("polished_blackstone_stairs", "facing", "south", "half", "bottom"));
    t.fill(16, 11, 31, 16, 16, 31, "gilded_blackstone");
    t.fill(15, 13, 31, 15, 15, 31, CHISELED);
    t.fill(17, 13, 31, 17, 15, 31, CHISELED);
    t.fill(15, 16, 31, 17, 16, 31, "gilded_blackstone");
    t.set(16, 17, 31, "gilded_blackstone");
    t.decor(15, 13, 30, "ledger_stack", "north");
    t.decor(17, 13, 30, "ledger_stack", "north");
    t.decor(19, 10, 31, "coin_tray", "north");
    t.decor(13, 10, 31, "ledger_stack", "north");
  }
}
