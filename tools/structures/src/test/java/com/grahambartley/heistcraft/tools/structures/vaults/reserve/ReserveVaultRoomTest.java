package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ReserveVaultRoomTest {

  @Test
  void seedsADiamondDoorInTheShell() {
    final Template t = ReserveVaultRoom.build("a");
    assertEquals(
        "heistcraft:sealed_door_seed[facing=east,height=4,metal=diamond,width=3]", t.get(0, 3, 10));
    assertEquals("minecraft:air", t.get(0, 4, 10));
    assertEquals(ReserveVaultRoom.SHELL, t.get(0, 8, 10));
  }

  @Test
  void holdsOrdinaryBonusAndTopBoxes() {
    final List<String> boxes =
        ReserveVaultRoom.build("a").fixtures().stream()
            .map(Fixture::kind)
            .filter(k -> k.startsWith("box_"))
            .toList();
    assertEquals(
        List.of(
            "box_ordinary", "box_ordinary", "box_ordinary", "box_ordinary", "box_bonus", "box_top"),
        boxes);
  }

  @ParameterizedTest
  @CsvSource({"a, minecraft:polished_deepslate", "b, minecraft:deepslate_bricks"})
  void pillarsChangeWithTheVariant(final String variant, final String pillar) {
    assertEquals(pillar, ReserveVaultRoom.build(variant).get(6, 5, 6));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void holdsOneCrewBoxAndItsTwoKeyholes(final String variant) {
    final List<String> kinds =
        ReserveVaultRoom.build(variant).fixtures().stream().map(Fixture::kind).toList();
    assertEquals(1, kinds.stream().filter("crew_box"::equals).count());
    assertEquals(2, kinds.stream().filter("twin_keyhole"::equals).count());
  }
}
