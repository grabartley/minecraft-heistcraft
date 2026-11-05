package com.grahambartley.moredoors.tools.structures.vaults.treasury;

import com.grahambartley.moredoors.tools.structures.template.Template;

final class Bounded {

  private Bounded() {}

  static void put(final Template t, final int x, final int y, final int z, final String state) {
    if (t.inside(x, y, z)) {
      t.set(x, y, z, state);
    }
  }
}
