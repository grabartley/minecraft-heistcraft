package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class BankHallTest {

  @Test
  void endsLongerAfterTheApproachIsCut() {
    final Template t = BankHall.build("plains", "a");
    assertEquals(List.of(35, 26, 37), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
  }

  @Test
  void dropsAJigsawToTheGoldLevel() {
    assertEquals(
        "heistcraft:vault/bank/level_gold", BankHall.build("desert", "b").jigsaws().get(0).pool());
  }

  @Test
  void clearsTheSkyAboveTheRoof() {
    assertEquals("minecraft:air", BankHall.build("savanna", "a").get(0, 25, 0));
  }
}
