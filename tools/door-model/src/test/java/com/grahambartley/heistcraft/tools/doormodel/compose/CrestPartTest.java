package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CrestPartTest {

  private final CrestPart part = new CrestPart();

  @Test
  void aCrestIsATurnedSquareWithABossAtTheMiddleOfTheLeaf() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of("{'part':'crest','material':'m','boss':'b','size':6,'proud':0.4}"),
            Recipes.plain(1, 2));
    assertEquals(
        Recipes.of(
            "{'name':'m','from':[-0.4,13,5],'to':[3.4,19,11],"
                + "'origin':[1.5,16,8],'rotation':[45,0,0]}"),
        cubes.get(0));
    assertEquals(Recipes.of("{'name':'b','from':[-0.55,15,7],'to':[3.55,17,9]}"), cubes.get(1));
  }

  @Test
  void aCrestSitsInTheMiddleBayOfAPanelledLeaf() {
    final LeafLayout layout =
        LeafLayout.of(
            Recipes.of(
                "{'rails':{'at':[16,32],'thickness':2},'mullions':{'count':2,'thickness':2}}"),
            new LeafSize(3, 3));
    final Bay bay = CrestPart.bay(Recipes.of("{}"), layout);
    assertEquals(1, bay.row());
    assertEquals(1, bay.column());
    assertEquals(2, CrestPart.bay(Recipes.of("{'row':7}"), layout).row());
  }

  @Test
  void aCrestOfNoSizeIsLeftOut() {
    assertEquals(
        List.of(),
        part.cubes(Recipes.of("{'part':'crest','material':'m','size':0}"), Recipes.plain(1, 2)));
  }
}
