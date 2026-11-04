package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.registry.DoorDefinition;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorWorldModelsTest {

  private static final RegisteredDoor PET_DOOR = door("pet_door");
  private static final List<RegisteredDoor> DOORS = List.of(door("glass_door"), PET_DOOR);

  private static RegisteredDoor door(final String name) {
    final DoorDefinition definition = mock(DoorDefinition.class);
    when(definition.id()).thenReturn(Identifier.of("more-doors", name));
    final RegisteredDoor door = mock(RegisteredDoor.class);
    when(door.definition()).thenReturn(definition);
    return door;
  }

  @ParameterizedTest
  @CsvSource({
    "more-doors, pet_door, 'facing=north,half=lower', true",
    "more-doors, pet_door, inventory, false",
    "more-doors, saloon_door, 'facing=north,half=lower', false",
    "minecraft, pet_door, 'facing=north,half=lower', false"
  })
  @DisplayName("only a placed variant of a listed door finds that door, never its item model")
  void findsOnlyPlacedVariantsOfListedDoors(
      final String namespace, final String door, final String variant, final boolean found) {
    assertEquals(
        found ? Optional.of(PET_DOOR) : Optional.empty(),
        DoorWorldModels.placedDoor(
            new ModelIdentifier(Identifier.of(namespace, door), variant), DOORS));
  }

  @Test
  @DisplayName("a model with no id belongs to no door")
  void noIdFindsNoDoor() {
    assertEquals(Optional.empty(), DoorWorldModels.placedDoor(null, DOORS));
  }
}
