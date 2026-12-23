package com.grahambartley.heistcraft.plan.follow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OpenSkyTest {

  private static final int ROOF = 20;

  @ParameterizedTest(name = "{1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "..... ..... ..... ..... ..... | an open field | true",
        "##### ##### ##### ##### ##### | under a roof | false",
        "##... ##... ##... ##... ##... | against a long wall | true",
        "##### ##### ##... ##... ##... | in the corner of two walls | true",
        "##### ##### ##.## ##### ##### | on a ladder shaft | false",
        "##### ##### ##..# ##..# ##### | under a wide hatch | false",
        "##### ##### ..#.. ..... ..... | on the doorstep under the lintel | false"
      })
  @DisplayName("open sky needs a clear column above and more open columns around than a shaft has")
  void above(final String columns, final String place, final boolean open) {
    final String cells = columns.replace(" ", "");
    assertEquals(
        open,
        OpenSky.above(new BlockPos(2, 5, 2), (x, z) -> cells.charAt(z * 5 + x) == '#' ? ROOF : 5));
  }
}
