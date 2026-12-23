package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.nbt.NbtOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ApproachTest {

  @ParameterizedTest
  @EnumSource(Approach.class)
  @DisplayName("an approach survives a save by its name")
  void codec(final Approach approach) {
    assertEquals(
        approach,
        Approach.CODEC
            .parse(
                NbtOps.INSTANCE, Approach.CODEC.encodeStart(NbtOps.INSTANCE, approach).getOrThrow())
            .getOrThrow());
  }
}
