package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LeafFrameTest {

  @Test
  void aLeafStandsUnlessItsRecipeSaysItLiesFlat() {
    assertEquals(LeafFrame.STANDING, LeafFrame.of(Map.of()));
    assertEquals(LeafFrame.FLAT, LeafFrame.of(Recipes.of("{'flat':true}")));
    assertThrows(IllegalArgumentException.class, () -> LeafFrame.of(Recipes.of("{'flat':1}")));
  }

  @Test
  void aStandingLeafIsLeftAsComposed() {
    final Map<String, Object> cube = Recipes.of("{'from':[0,1,2],'to':[3,4,5]}");
    assertSame(cube, LeafFrame.STANDING.lay(cube));
  }

  @Test
  void layingFlatTurnsDepthUpRowsAcrossAndColumnsAlong() {
    final Map<String, Object> laid =
        LeafFrame.FLAT.lay(
            Recipes.of(
                "{'name':'n','from':[13,1,2],'to':[16,4,5],'origin':[14,2,3],"
                    + "'rotation':[45,0,0],'keep':['west','east','up','north']}"));
    assertEquals(Recipes.of("{'p':[2,13,1]}").get("p"), laid.get("from"));
    assertEquals(Recipes.of("{'p':[5,16,4]}").get("p"), laid.get("to"));
    assertEquals(Recipes.of("{'p':[3,14,2]}").get("p"), laid.get("origin"));
    assertEquals(Recipes.of("{'p':[0,45,0]}").get("p"), laid.get("rotation"));
    assertEquals(List.of("down", "up", "south", "west"), laid.get("keep"));
    assertEquals("n", laid.get("name"));
  }

  @Test
  void aFlatLeafCutsAlongXAndZAndIsAsLowAsOneCell() {
    assertEquals(
        List.of(0, 2, 1),
        List.of(LeafFrame.FLAT.along(), LeafFrame.FLAT.up(), LeafFrame.FLAT.depth()));
    assertEquals(
        List.of(2, 1, 0),
        List.of(LeafFrame.STANDING.along(), LeafFrame.STANDING.up(), LeafFrame.STANDING.depth()));
    assertEquals(new LeafSize(1, 1), LeafFrame.FLAT.sizes().get(0));
    assertEquals(new LeafSize(1, 2), LeafFrame.STANDING.sizes().get(0));
  }
}
