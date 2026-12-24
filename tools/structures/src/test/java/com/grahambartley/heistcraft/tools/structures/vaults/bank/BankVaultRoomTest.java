package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class BankVaultRoomTest {

  @ParameterizedTest
  @CsvSource({"2, 12", "3, 12", "5, 13"})
  void centresTheSeedOnTheDoor(final int width, final int x) {
    assertEquals(x, BankVaultRoom.seedX(width));
  }

  @Test
  void theGoldRoomHasABonusBox() {
    final List<String> boxes = kinds("gold");
    assertTrue(boxes.contains("box_bonus"));
    assertFalse(boxes.contains("box_top"));
    assertFalse(boxes.contains("crew_box"));
  }

  @Test
  void theDiamondRoomHasATopBoxAndACisternBelow() {
    final Template t = BankVaultRoom.build("diamond", "a", 5, 5);
    assertTrue(kinds("diamond").contains("box_top"));
    assertEquals("heistcraft:vault/bank/cistern", t.jigsaws().get(0).pool());
  }

  @Test
  void leavesTheTopBoxRoomToOpen() {
    assertEquals("minecraft:air", BankVaultRoom.build("diamond", "a", 5, 5).get(11, 3, 17));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void holdsOneCrewBoxAndItsTwoKeyholes(final String variant) {
    final List<String> kinds =
        BankVaultRoom.build("diamond", variant, 5, 5).fixtures().stream()
            .map(Fixture::kind)
            .toList();
    assertEquals(1, kinds.stream().filter("crew_box"::equals).count());
    assertEquals(2, kinds.stream().filter("twin_keyhole"::equals).count());
  }

  private static List<String> kinds(final String metal) {
    return BankVaultRoom.build(metal, "a", 3, 4).fixtures().stream().map(Fixture::kind).toList();
  }
}
