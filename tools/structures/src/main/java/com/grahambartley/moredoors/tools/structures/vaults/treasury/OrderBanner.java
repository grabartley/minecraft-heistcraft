package com.grahambartley.moredoors.tools.structures.vaults.treasury;

import com.grahambartley.moredoors.tools.structures.decor.Furnishing;
import com.grahambartley.moredoors.tools.structures.template.Template;
import java.util.List;

final class OrderBanner {

  static final List<Furnishing.Pattern> PATTERNS =
      List.of(
          new Furnishing.Pattern("border", "yellow"), new Furnishing.Pattern("rhombus", "yellow"));

  private OrderBanner() {}

  static void hang(final Template t, final int x, final int y, final int z, final String facing) {
    Furnishing.banner(t, x, y, z, facing, "black", PATTERNS);
  }
}
