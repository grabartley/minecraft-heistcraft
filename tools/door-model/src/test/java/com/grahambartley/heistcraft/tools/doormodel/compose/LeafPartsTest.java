package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LeafPartsTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "slab",
        "frame",
        "rails",
        "bays",
        "bands",
        "handle",
        "crest",
        "glint",
        "bars",
        "porthole"
      })
  void knowsEveryPart(final String name) {
    assertInstanceOf(LeafPart.class, LeafParts.of(name));
  }

  @Test
  void refusesAPartItDoesNotKnow() {
    assertThrows(IllegalArgumentException.class, () -> LeafParts.of("hinge"));
  }

  @ParameterizedTest
  @CsvSource({
    "slab,true",
    "frame,true",
    "rails,true",
    "bays,true",
    "bands,true",
    "bars,true",
    "handle,false",
    "crest,false",
    "glint,false",
    "porthole,false",
    "creep,false",
    "spots,false",
    "cluster,false",
    "flap,false"
  })
  void onlyPartsThatRunAcrossTheLeafStretchWhenItGrows(final String name, final boolean stretches) {
    assertEquals(stretches, LeafParts.of(name).stretches());
  }
}
