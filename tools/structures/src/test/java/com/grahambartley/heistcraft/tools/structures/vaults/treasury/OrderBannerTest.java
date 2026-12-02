package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OrderBannerTest {

  @ParameterizedTest
  @ValueSource(strings = {"north", "south"})
  void hangsABlackBannerWithTheOrdersPatterns(final String facing) {
    final Template t = new Template("test", 2, 2, 2);
    OrderBanner.hang(t, 1, 1, 1, facing);
    assertEquals("minecraft:black_wall_banner[facing=" + facing + "]", t.get(1, 1, 1));
    assertEquals("minecraft:banner", t.blockData().get(new Pos(1, 1, 1)).get("id"));
    assertEquals("border", OrderBanner.PATTERNS.get(0).pattern());
    assertEquals("rhombus", OrderBanner.PATTERNS.get(1).pattern());
  }
}
