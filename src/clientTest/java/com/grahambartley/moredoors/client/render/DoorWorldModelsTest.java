package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorWorldModelsTest {

  private static final Set<Identifier> DOORS = Set.of(Identifier.of("more-doors", "pet_door"));

  @ParameterizedTest
  @CsvSource({
    "pet_door, 'facing=north,half=lower', true",
    "pet_door, inventory, false",
    "glass_door, 'facing=north,half=lower', false"
  })
  @DisplayName("only a placed variant of a listed door counts, never its item model")
  void onlyPlacedVariantsOfListedDoorsMatch(
      final String door, final String variant, final boolean matches) {
    assertEquals(
        matches,
        DoorWorldModels.isPlacedModelOf(
            new ModelIdentifier(Identifier.of("more-doors", door), variant), DOORS));
  }
}
