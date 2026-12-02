package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoalRampTest {

  @Test
  void climbsEastToTheCoalYard() {
    final Template t = CoalRamp.build("a");
    assertEquals(
        "minecraft:stone_brick_stairs[facing=east,half=bottom,shape=straight]", t.get(2, 3, 4));
    assertEquals(
        "minecraft:stone_brick_stairs[facing=east,half=bottom,shape=straight]", t.get(11, 12, 4));
    assertEquals("minecraft:dirt_path", t.get(CoalRamp.END, CoalRamp.TOP, 4));
  }

  @ParameterizedTest
  @CsvSource({"a, 1, 6", "b, 6, 2"})
  void heapsCoalAndABarrelByVariant(final String variant, final int heapZ, final int barrelZ) {
    final Template t = CoalRamp.build(variant);
    assertEquals("minecraft:coal_block", t.get(CoalRamp.END - 4, CoalRamp.TOP + 2, heapZ));
    assertEquals("minecraft:barrel", t.get(CoalRamp.END - 3, CoalRamp.TOP + 1, barrelZ));
  }
}
