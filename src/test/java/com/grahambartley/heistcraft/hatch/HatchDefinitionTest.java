package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.registry.DoorTransparency;
import java.util.Optional;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class HatchDefinitionTest {

  private static HatchDefinition named(final String name) {
    return new HatchDefinition(
        name,
        BlockSetType.OAK,
        AbstractBlock.Settings::create,
        DoorTransparency.CUTOUT,
        Optional.empty(),
        false);
  }

  @ParameterizedTest
  @ValueSource(strings = {"oak_door", "_hatch", "Oak_hatch", "hatch"})
  @DisplayName("a hatch name ends in _hatch")
  void refusesOtherNames(final String name) {
    assertThrows(IllegalArgumentException.class, () -> named(name));
  }

  @Test
  @DisplayName("a hatch name that ends in _hatch is accepted")
  void acceptsAHatchName() {
    assertDoesNotThrow(() -> named("oak_hatch"));
  }
}
