package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.sound.BlockSoundGroup;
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

  @Test
  @DisplayName("every registered door sounds like the material its style declares")
  void everyRegisteredDoorSoundsLikeItsDeclaredMaterial() {
    ModDoors.register(new RecordingDoorRegistrations());

    for (final RegisteredDoor door : ModDoors.doors()) {
      final BlockSoundGroup declared =
          new Block(door.definition().blockSettings().get()).getDefaultState().getSoundGroup();

      assertEquals(
          declared,
          door.block().getDefaultState().getSoundGroup(),
          door.name() + " should keep the sounds its settings declare");
    }
  }

  @Test
  @DisplayName("the glass door breaks and steps like glass, not like the oak it opens like")
  void theGlassDoorSoundsLikeGlass() {
    ModDoors.register(new RecordingDoorRegistrations());

    final RegisteredDoor glass =
        ModDoors.doors().stream()
            .filter(door -> door.name().equals("glass_door"))
            .findFirst()
            .orElseThrow();

    assertEquals(BlockSoundGroup.GLASS, glass.block().getDefaultState().getSoundGroup());
  }
}
