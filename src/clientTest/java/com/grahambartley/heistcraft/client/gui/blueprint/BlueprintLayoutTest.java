package com.grahambartley.heistcraft.client.gui.blueprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardRoute;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BlueprintLayoutTest {

  private static final CasedRoom LOW =
      new CasedRoom(0, "bank.hall", new BlockBox(0, 10, 0, 19, 14, 9), List.of());
  private static final CasedRoom SMALL =
      new CasedRoom(1, "bank.cistern", new BlockBox(2, 10, 2, 5, 14, 5), List.of());
  private static final CasedRoom HIGH =
      new CasedRoom(2, "bank.level_iron", new BlockBox(0, 20, 0, 9, 24, 9), List.of());

  private static BlueprintRecord record(
      final List<CasedRoom> rooms, final List<GuardRoute> routes) {
    return new BlueprintRecord(Optional.empty(), false, rooms, routes);
  }

  @Test
  @DisplayName("each distinct room floor is a level, lowest first")
  void levelsByFloor() {
    final BlueprintLayout layout =
        BlueprintLayout.of(record(List.of(HIGH, LOW, SMALL), List.of()), 0, 0, 100);
    assertEquals(List.of(10, 20), layout.floors());
    assertEquals(2, layout.levels());
    assertEquals(0, layout.levelOf(5));
    assertEquals(0, layout.levelOf(19));
    assertEquals(1, layout.levelOf(20));
    assertTrue(layout.onLevel(LOW, 0));
    assertTrue(layout.onLevel(HIGH, 1));
    assertFalse(layout.onLevel(HIGH, 0));
  }

  @Test
  @DisplayName("an empty plan still has one level")
  void emptyHasOneLevel() {
    assertEquals(1, BlueprintLayout.of(BlueprintRecord.BLANK, 0, 0, 100).levels());
  }

  @Test
  @DisplayName("the plan fits its longest side to the map and centres the other")
  void fitsAndCentres() {
    final BlueprintLayout layout = BlueprintLayout.of(record(List.of(LOW), List.of()), 10, 20, 100);
    assertEquals(5.0, layout.scale());
    assertEquals(10, layout.screenX(0));
    assertEquals(110, layout.screenX(20));
    assertEquals(45, layout.screenY(0));
    assertEquals(95, layout.screenY(10));
    assertEquals(new BlueprintLayout.Rect(10, 45, 110, 95), layout.rect(LOW.box()));
  }

  @Test
  @DisplayName("route stops outside every room widen the plan")
  void stopsWidenThePlan() {
    final GuardRoute route =
        new GuardRoute(
            UUID.randomUUID(), "entity.heistcraft.turnkey", List.of(new BlockPos(39, 10, 0)));
    final BlueprintLayout layout =
        BlueprintLayout.of(record(List.of(LOW), List.of(route)), 0, 0, 80);
    assertEquals(2.0, layout.scale());
  }

  @Test
  @DisplayName("the smallest room under the mouse on the shown level is the one picked")
  void picksTheSmallestRoom() {
    final BlueprintLayout layout =
        BlueprintLayout.of(record(List.of(LOW, SMALL, HIGH), List.of()), 0, 0, 100);
    final List<CasedRoom> rooms = List.of(LOW, SMALL, HIGH);
    assertEquals(Optional.of(SMALL), layout.roomAt(rooms, 0, layout.screenX(3), layout.screenY(3)));
    assertEquals(Optional.of(LOW), layout.roomAt(rooms, 0, layout.screenX(15), layout.screenY(3)));
    assertEquals(Optional.of(HIGH), layout.roomAt(rooms, 1, layout.screenX(3), layout.screenY(3)));
    assertEquals(Optional.empty(), layout.roomAt(rooms, 1, layout.screenX(15), layout.screenY(3)));
  }
}
