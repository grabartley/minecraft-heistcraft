package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GatehouseTest {

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void buildsAFullHeightTemplateForEachVariant(final String variant) {
    final Template t = Gatehouse.build(variant);
    assertEquals("vault/black_treasury/gatehouse_" + variant, t.path());
    assertEquals(List.of(37, 82, 31), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
  }

  @Test
  void joinsTheVaultRoomBehindAndBridgesOnBothSides() {
    final List<Jigsaw> jigsaws = Gatehouse.build("a").jigsaws();
    assertEquals(
        List.of(
            new Jigsaw(
                new Pos(18, 14, 30),
                "south",
                "treasury_door",
                "treasury_room",
                "heistcraft:vault/black_treasury/vault_room",
                "minecraft:polished_blackstone"),
            new Jigsaw(
                new Pos(0, 14, 17),
                "west",
                "treasury_gate",
                "treasury_bridge",
                "heistcraft:vault/black_treasury/bridge",
                "minecraft:polished_blackstone"),
            new Jigsaw(
                new Pos(36, 14, 17),
                "east",
                "treasury_gate",
                "treasury_bridge",
                "heistcraft:vault/black_treasury/bridge",
                "minecraft:polished_blackstone")),
        jigsaws);
  }

  @ParameterizedTest
  @CsvSource({"a,8", "b,12"})
  void exemptsTheCorbelsItsTowersHave(final String variant, final long expected) {
    final long overhangs =
        Gatehouse.build(variant).exemptions().stream()
            .filter(e -> e.rule().equals("OVERHANG"))
            .count();
    assertEquals(expected, overhangs);
  }

  @Test
  void hangsFourChainsFromTheRoof() {
    assertEquals(
        List.of(new Pos(13, 31, 11), new Pos(23, 31, 11), new Pos(13, 31, 24), new Pos(23, 31, 24)),
        Gatehouse.build("a").fixtures().stream()
            .filter(f -> f.kind().equals("chain"))
            .map(Fixture::pos)
            .toList());
  }

  @Test
  void onlyVariantACrownsTheRearTowersWithSpires() {
    assertEquals("minecraft:blackstone", Gatehouse.build("a").get(7, 35, 27));
    assertNull(Gatehouse.build("b").get(7, 35, 27));
  }

  @Test
  void clearsRockUpToItsRoofButLeavesTheCeilingForTheChains() {
    final Template t = Gatehouse.build("a");
    assertEquals("minecraft:air", t.get(0, 0, 0));
    assertEquals("minecraft:air", t.get(0, GatehouseGrid.ROOF, 0));
    assertNull(t.get(0, GatehouseGrid.ROOF + 1, 0));
  }
}
