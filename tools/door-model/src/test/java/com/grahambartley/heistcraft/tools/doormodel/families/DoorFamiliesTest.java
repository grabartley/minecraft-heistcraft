package com.grahambartley.heistcraft.tools.doormodel.families;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DoorFamiliesTest {

  @TempDir Path root;

  @ParameterizedTest
  @CsvSource({
    "dutch_door,DutchDoor",
    "pet_door,PetDoor",
    "bookshelf_door,BookshelfDoor",
    "saloon_door,SaloonDoor",
    "stained_glass_door,StainedGlassDoor",
    "camouflage_door,CamouflageDoor",
    "shoji_door,PanelDoorFamily",
    "drawbridge_door,PanelDoorFamily"
  })
  void namesTheFamilyForEachSpecialStyle(final String style, final String family) {
    assertEquals(family, DoorFamilies.of(style, root).orElseThrow().getClass().getSimpleName());
  }

  @ParameterizedTest
  @ValueSource(strings = {"vault_door", "sandstone_door", "glass_door", ""})
  void otherStylesUseThePlainSlicer(final String style) {
    assertTrue(DoorFamilies.of(style, root).isEmpty());
  }

  @Test
  void thePetDoorReadsItsFlapFromTheArtFolder() throws IOException {
    final DoorFamily pet = DoorFamilies.of("pet_door", root).orElseThrow();
    final UncheckedIOException missing =
        assertThrows(
            UncheckedIOException.class,
            () ->
                pet.slice(
                    FamilyProjects.project(List.of(), "minecraft:block/oak_planks"),
                    root.resolve("assets")));
    assertTrue(
        missing
            .getMessage()
            .contains(Path.of("pet_door", "source", "flap_cut_source.json").toString()));
  }
}
