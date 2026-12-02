package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrewRoomTest {

  @Test
  void theCrewRoomIsShutteredFromTheHall() {
    final Template t = new Template("x", 41, 17, 25);
    CrewRoom.walls(t, 17);
    assertEquals(6, t.fixtures().stream().filter(f -> f.kind().equals("shutter")).count());
    assertEquals(new Pos(4, 2, 19), t.fixtures().get(0).pos());
  }

  @ParameterizedTest
  @CsvSource({"a, 2", "b, 4"})
  void theCakeIsPartlyEaten(final String variant, final String bites) {
    final Template t = new Template("x", 41, 17, 25);
    CrewRoom.furnish(t, variant);
    assertEquals("minecraft:cake[bites=" + bites + "]", t.get(2, 3, 22));
  }
}
