package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ForemansOfficeTest {

  @ParameterizedTest
  @CsvSource({"a, north", "b, west"})
  void turnsTheForemansChairByVariant(final String variant, final String facing) {
    final Template t = new Template("x", 41, 17, 25);
    ForemansOffice.build(t, 17, variant);
    assertEquals("minecraft:dark_oak_stairs[facing=" + facing + ",half=bottom]", t.get(33, 9, 2));
  }

  @Test
  void keepsTheDaybookAndAKeyRack() {
    final Template t = new Template("x", 41, 17, 25);
    ForemansOffice.build(t, 17, "a");
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.mint.foreman.title"));
    assertEquals("heistcraft:key_rack[facing=south]", t.get(32, 11, 1));
  }
}
