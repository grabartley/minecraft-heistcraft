package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DoorFamiliesTest {

  @ParameterizedTest
  @CsvSource({
    "bookshelf_door,BookshelfDoor",
    "saloon_door,SaloonDoor",
    "camouflage_door,CamouflageDoor"
  })
  void namesTheFamilyForEachSpecialStyle(final String style, final String family) {
    assertEquals(family, DoorFamilies.of(style).orElseThrow().getClass().getSimpleName());
  }

  @ParameterizedTest
  @ValueSource(strings = {"vault_door", "dutch_door", "shoji_door", ""})
  void otherStylesUseThePlainSlicer(final String style) {
    assertTrue(DoorFamilies.of(style).isEmpty());
  }
}
