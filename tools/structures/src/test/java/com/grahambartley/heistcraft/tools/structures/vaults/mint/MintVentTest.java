package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MintVentTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:lantern[hanging=false]", "b, minecraft:soul_lantern[hanging=false]"})
  void lightsEveryEightBlocks(final String variant, final String lantern) {
    final Template t = MintVent.build(variant);
    assertEquals(lantern, t.get(2, 5, 2));
    assertEquals(lantern, t.get(4, 21, 2));
  }

  @Test
  void joinsTheHeadAboveAndTheFoundryBelow() {
    final Template t = MintVent.build("a");
    assertEquals(
        List.of("mint_vent_top", "mint_vent_bottom"),
        t.jigsaws().stream().map(j -> j.name()).toList());
  }
}
