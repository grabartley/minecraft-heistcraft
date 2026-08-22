package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModDoorsTest {

  @Test
  @DisplayName("no two styles claim the same name, which would shadow one of them")
  void everyDefinedStyleHasItsOwnName() {
    final List<String> names = ModDoors.DEFINITIONS.stream().map(DoorDefinition::name).toList();

    assertEquals(names.size(), Set.copyOf(names).size());
  }

  @Test
  @DisplayName("registering produces exactly one door per declared style")
  void registersEveryDeclaredStyle() {
    final RecordingDoorRegistrations registrations = new RecordingDoorRegistrations();

    ModDoors.register(registrations);

    assertEquals(ModDoors.DEFINITIONS.size(), ModDoors.doors().size());
    assertEquals(ModDoors.DEFINITIONS.size(), registrations.blocks().size());
    assertEquals(ModDoors.DEFINITIONS.size(), registrations.items().size());
    assertEquals(
        ModDoors.DEFINITIONS, ModDoors.doors().stream().map(RegisteredDoor::definition).toList());
  }
}
