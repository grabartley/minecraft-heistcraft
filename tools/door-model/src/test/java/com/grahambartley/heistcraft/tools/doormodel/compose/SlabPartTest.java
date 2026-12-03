package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class SlabPartTest {

  private final SlabPart part = new SlabPart();

  @Test
  void fillsTheWholeLeafByDefault() {
    assertEquals(
        List.of(Recipes.of("{'name':'m','from':[0,0,0],'to':[3,32,16]}")),
        part.cubes(Recipes.of("{'part':'slab','material':'m'}"), Recipes.plain(1, 2)));
  }

  @Test
  void aSlabInsideAFrameTucksUnderItAndKeepsItsBroadFaces() {
    assertEquals(
        List.of(
            Recipes.of(
                "{'name':'m','from':[1,3.5,1.5],'to':[2,30.5,14.5],'keep':['west','east']}")),
        part.cubes(
            Recipes.of("{'part':'slab','material':'m','depth':[1,2],'within':'frame'}"),
            Recipes.framed(1, 2)));
  }

  @Test
  void aSlabInsideNoFrameStopsAtTheLeafEdge() {
    assertEquals(new Span(0, 32), SlabPart.tucked(new Span(0, 32), 32));
  }
}
