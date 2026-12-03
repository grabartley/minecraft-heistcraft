package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

  @ParameterizedTest
  @CsvSource({"{}, 1", "{'row':0}, 0", "{'row':2}, 2", "{'row':7}, 2", "{'row':-3}, 0"})
  void aCrestSitsInTheMiddleColumnOfTheRowAskedFor(final String spec, final int row) {
    final LeafLayout layout =
        LeafLayout.of(
            Recipes.of(
                "{'rails':{'at':[16,32],'thickness':2},'mullions':{'count':2,'thickness':2}}"),
            new LeafSize(3, 3));
    final Bay bay = CrestPart.bay(Recipes.of(spec), layout);
    assertEquals(row, bay.row());
    assertEquals(1, bay.column());
  }

  @Test
  void aCrestOfNoSizeIsLeftOut() {
    assertEquals(
        List.of(),
        part.cubes(Recipes.of("{'part':'crest','material':'m','size':0}"), Recipes.plain(1, 2)));
  }
}
