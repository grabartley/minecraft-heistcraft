package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FoundryTest {

  @Test
  void ringsTwoBellsByTheirPulls() {
    final List<Fixture> bells =
        Foundry.build("a").fixtures().stream().filter(f -> f.kind().equals("bell")).toList();
    assertEquals(
        List.of(new Pos(37, 5, 7), new Pos(13, 5, 7)), bells.stream().map(Fixture::pos).toList());
  }

  @Test
  void connectsToTheVentTheAditAndTheVaultRoom() {
    assertEquals(
        List.of("mint_foundry_top", "mint_adit_in", "mint_room_door"),
        Foundry.build("b").jigsaws().stream().map(j -> j.name()).toList());
  }

  @ParameterizedTest
  @CsvSource({"a, minecraft:water_cauldron[level=3]", "b, minecraft:cauldron"})
  void quenchesInTheVariantsCauldron(final String variant, final String cauldron) {
    assertEquals(cauldron, Foundry.build(variant).get(6, 2, 16));
  }

  @Test
  void keepsThePourLog() {
    assertEquals(Foundry.PAY, Foundry.build("a").blockData().get(new Pos(12, 2, 8)).get("Book"));
  }

  @Test
  void marksTheAdit() {
    assertEquals(
        List.of(new Pos(3, 2, 11)),
        Foundry.build("a").fixtures().stream()
            .filter(f -> f.kind().equals("entrance"))
            .map(Fixture::pos)
            .toList());
  }

  @Test
  void marksTheWayInByTheVent() {
    assertEquals(
        List.of(new Pos(3, 2, 3)),
        Foundry.build("a").fixtures().stream()
            .filter(f -> f.kind().equals("vent_way"))
            .map(Fixture::pos)
            .toList());
  }
}
