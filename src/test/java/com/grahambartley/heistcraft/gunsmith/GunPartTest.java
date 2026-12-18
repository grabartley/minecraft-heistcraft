package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GunPartTest {

  @Test
  @DisplayName("the six common parts are crafted, the three rare parts are not")
  void crafted() {
    assertEquals(
        List.of(
            GunPart.FRAME,
            GunPart.SHORT_BARREL,
            GunPart.LONG_BARREL,
            GunPart.TRIGGER_GROUP,
            GunPart.SPRING,
            GunPart.STOCK),
        Stream.of(GunPart.values()).filter(GunPart::crafted).toList());
    assertEquals(
        List.of(GunPart.AUTOMATIC_SEAR, GunPart.RIFLED_BARREL, GunPart.PRECISION_BOLT),
        Stream.of(GunPart.values()).filter(part -> !part.crafted()).toList());
  }
}
