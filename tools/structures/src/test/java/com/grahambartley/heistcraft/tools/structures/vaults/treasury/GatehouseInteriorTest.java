package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GatehouseInteriorTest {

  private static Template interior(final String variant) {
    final Template t = new Template("test", GatehouseGrid.W, GatehouseGrid.H, GatehouseGrid.D);
    GatehouseInterior.build(t, variant);
    return t;
  }

  private static long count(final Template t, final String kind) {
    return t.fixtures().stream().map(Fixture::kind).filter(kind::equals).count();
  }

  @ParameterizedTest
  @CsvSource({
    "a, minecraft:chiseled_polished_blackstone",
    "b, minecraft:polished_blackstone_bricks"
  })
  void theVariantPicksThePillarStone(final String variant, final String stone) {
    assertEquals(stone, interior(variant).get(11, 15, 12));
  }

  @ParameterizedTest
  @CsvSource({"shutter, 12", "barracks, 2"})
  void fitsShuttersAndBarracks(final String kind, final long expected) {
    assertEquals(expected, count(interior("a"), kind));
  }

  @Test
  void opensADoorwayThroughTheTributeWall() {
    assertEquals("minecraft:air", interior("a").get(18, 17, 23));
  }

  @Test
  void collectsTheLoreOfAllThreeHalls() {
    assertEquals(9, interior("a").loreKeys().size());
  }

  @Test
  @SuppressWarnings("unchecked")
  void theBarracksLecternHoldsTheStandingOrder() {
    final Template t = interior("a");
    assertEquals("minecraft:lectern[facing=south,has_book=true,powered=false]", t.get(18, 15, 7));
    final Map<String, Object> book =
        (Map<String, Object>) t.blockData().get(new Pos(18, 15, 7)).get("Book");
    assertEquals(GatehouseInterior.standingOrder(), book);
    final Map<String, Object> content =
        (Map<String, Object>)
            ((Map<String, Object>) book.get("components")).get("minecraft:written_book_content");
    assertEquals("The Auditor", content.get("author"));
  }
}
