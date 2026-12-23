package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GatehouseFittingsTest {

  private static Template fittings() {
    final Template t = new Template("test", GatehouseGrid.W, GatehouseGrid.H, GatehouseGrid.D);
    GatehouseFittings.build(t);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "lamp, 3",
    "bell, 1",
    "bell_pull, 1",
    "turnkey_post, 3",
    "bailiff_post, 2",
    "bellringer_post, 1",
    "route, 4",
    "entrance, 1",
    "way_out, 1",
    "box_rescue, 1"
  })
  void placesEveryFixture(final String kind, final long expected) {
    assertEquals(
        expected, fittings().fixtures().stream().map(Fixture::kind).filter(kind::equals).count());
  }

  @Test
  void hangsTheBellOverTheHallWithAPullBelow() {
    final Template t = fittings();
    assertEquals("minecraft:bell[attachment=ceiling,facing=east]", t.get(17, 23, 17));
    assertEquals(
        Fixture.at("bell_pull", new Pos(17, 16, 13)),
        t.fixtures().stream().filter(f -> f.kind().equals("bell_pull")).findFirst().orElseThrow());
  }

  @Test
  void onlyTheCeilingLampIsOutOfReach() {
    final Template t = fittings();
    assertEquals(1, t.exemptions().size());
    assertEquals(new Pos(17, 27, 17), t.exemptions().get(0).pos());
  }

  @Test
  void opensTheBackDoorUnderAGildedLintel() {
    final Template t = fittings();
    assertEquals("minecraft:air", t.get(18, 15, 29));
    assertEquals("minecraft:gilded_blackstone", t.get(16, 19, 29));
  }

  @Test
  void marksTheSecondGateAsAMainWayIn() {
    assertEquals(
        List.of(new Pos(GatehouseGrid.x(24), GatehouseGrid.DECK + 1, GatehouseGrid.z(12))),
        fittings().fixtures().stream()
            .filter(f -> f.kind().equals("main_way"))
            .map(Fixture::pos)
            .toList());
  }
}
