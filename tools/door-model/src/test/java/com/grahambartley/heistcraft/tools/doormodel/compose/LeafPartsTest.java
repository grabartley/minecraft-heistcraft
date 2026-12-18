package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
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
}
