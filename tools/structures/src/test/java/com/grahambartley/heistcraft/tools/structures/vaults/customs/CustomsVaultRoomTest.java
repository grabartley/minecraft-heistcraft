package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class CustomsVaultRoomTest {

  @Test
  void seedsACopperDoor() {
    assertEquals(
        "heistcraft:sealed_door_seed[facing=east,height=3,metal=copper,width=2]",
        CustomsVaultRoom.build("a").get(0, 2, 8));
  }

  @ParameterizedTest
  @CsvSource({"a, 15", "b, 16"})
  void placesTheBonusBoxInTheThirdRow(final String variant, final int x) {
    final Fixture bonus =
        CustomsVaultRoom.build(variant).fixtures().stream()
            .filter(f -> f.kind().equals("box_bonus"))
            .findFirst()
            .orElseThrow();
    assertEquals(new Pos(x, 2, 5), bonus.pos());
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void holdsOneCrewBoxAndItsTwoKeyholes(final String variant) {
    final List<String> kinds =
        CustomsVaultRoom.build(variant).fixtures().stream().map(Fixture::kind).toList();
    assertEquals(1, kinds.stream().filter("crew_box"::equals).count());
    assertEquals(2, kinds.stream().filter("twin_keyhole"::equals).count());
  }
}
