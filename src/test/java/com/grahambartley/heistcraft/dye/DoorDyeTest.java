package com.grahambartley.heistcraft.dye;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Optional;
import net.minecraft.util.DyeColor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DoorDyeTest {

  @ParameterizedTest
  @EnumSource(DyeColor.class)
  @DisplayName("every vanilla dye has its own door dye, named as vanilla names it")
  void everyDyeHasADoorDye(final DyeColor color) {
    final DoorDye dye = DoorDye.of(color);

    assertEquals(Optional.of(color), dye.color());
    assertEquals(color.getName(), dye.asString());
  }

  @Test
  @DisplayName("no colour is the undyed door")
  void noColourIsUndyed() {
    assertEquals(DoorDye.UNDYED, DoorDye.of(null));
    assertEquals(Optional.empty(), DoorDye.UNDYED.color());
    assertEquals("undyed", DoorDye.UNDYED.asString());
  }

  @Test
  @DisplayName("there is one door dye per vanilla dye, plus undyed")
  void thereIsOnePerDyePlusUndyed() {
    assertEquals(DyeColor.values().length + 1, DoorDye.values().length);
    assertEquals(
        DoorDye.values().length,
        Arrays.stream(DoorDye.values()).map(DoorDye::asString).distinct().count());
  }

  @ParameterizedTest
  @EnumSource(DoorDye.class)
  @DisplayName("a dye read back by its saved name is the dye that was saved")
  void aDyeRoundTripsThroughItsName(final DoorDye dye) {
    assertEquals(dye, DoorDye.named(dye.asString()));
  }

  @Test
  @DisplayName("a name nobody wrote reads as undyed rather than failing the chunk")
  void anUnknownNameIsUndyed() {
    assertEquals(DoorDye.UNDYED, DoorDye.named(""));
    assertEquals(DoorDye.UNDYED, DoorDye.named("chartreuse"));
  }
}
