package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultClearTest {

  private static final BlockBox HALL = new BlockBox(0, 50, 0, 20, 80, 20);
  private static final VaultClear FLOOR = new VaultClear("/hall_", 16);

  @ParameterizedTest
  @CsvSource({"66,true", "67,false", "80,false", "81,true"})
  @DisplayName("a piece is clear while no ground stands over its clear height inside its box")
  void groundOverTheFloor(final int rock, final boolean clear) {
    assertEquals(clear, FLOOR.isClear(HALL, (x, y, z) -> y == rock && x == 20 && z == 20));
  }

  @Test
  @DisplayName("every corner of the piece is read")
  void readsTheCorners() {
    assertEquals(false, FLOOR.isClear(HALL, (x, y, z) -> y == 70 && x == 0 && z == 20));
  }

  @Test
  @DisplayName("the data form names a piece and a height")
  void codec() {
    assertEquals(
        FLOOR,
        VaultClear.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString("{\"piece\": \"/hall_\", \"y\": 16}"))
            .getOrThrow());
  }
}
