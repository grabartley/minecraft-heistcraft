package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;

class CustomsHallTest {

  @Test
  void standsOnItsPlinthAndRingsABell() {
    final Template t = CustomsHall.build("temperate", "a");
    assertEquals(List.of(31, 36, 26), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertTrue(
        t.fixtures().stream()
            .anyMatch(f -> f.kind().equals("bell") && f.pos().equals(new Pos(15, 32, 10))));
  }

  @Test
  void connectsToThePierAndTheStairwell() {
    assertEquals(
        List.of("customs_pier", "customs_stairs"),
        CustomsHall.build("cold", "b").jigsaws().stream().map(j -> j.name()).toList());
  }

  @Test
  void keepsTheTideBookOnTheCounter() {
    assertEquals(
        CustomsHall.TAX,
        CustomsHall.build("temperate", "b").blockData().get(new Pos(17, 17, 11)).get("Book"));
  }

  @Test
  void marksTheWayInFromTheSeaDoor() {
    assertEquals(
        List.of(new Pos(15, 17, 4)),
        CustomsHall.build("temperate", "a").fixtures().stream()
            .filter(f -> f.kind().equals("sea_door_way"))
            .map(Fixture::pos)
            .toList());
  }
}
