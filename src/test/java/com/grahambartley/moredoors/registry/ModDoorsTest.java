package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.sound.BlockSoundGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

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

  private static List<Arguments> materialSounds() {
    return List.of(
        Arguments.of("glass_door", BlockSoundGroup.GLASS),
        Arguments.of("ice_door", BlockSoundGroup.GLASS),
        Arguments.of("tuff_brick_door", BlockSoundGroup.TUFF_BRICKS),
        Arguments.of("gilded_blackstone_door", BlockSoundGroup.GILDED_BLACKSTONE),
        Arguments.of("bone_door", BlockSoundGroup.BONE),
        Arguments.of("mushroom_door", BlockSoundGroup.NETHER_WOOD),
        Arguments.of("amethyst_door", BlockSoundGroup.AMETHYST_BLOCK),
        Arguments.of("sculk_door", BlockSoundGroup.SCULK),
        Arguments.of("wrought_iron_door", BlockSoundGroup.METAL),
        Arguments.of("keep_door", BlockSoundGroup.WOOD));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("materialSounds")
  @DisplayName("a door breaks and steps like its material, not like the door it opens like")
  void aDoorSoundsLikeItsMaterial(final String style, final BlockSoundGroup expected) {
    final DoorDefinition definition =
        ModDoors.DEFINITIONS.stream()
            .filter(declared -> declared.name().equals(style))
            .findFirst()
            .orElseThrow();
    final RegisteredDoor door =
        new DoorRegistrar(new RecordingDoorRegistrations()).register(definition);

    assertEquals(expected, door.block().getDefaultState().getSoundGroup());
  }

  @Test
  @DisplayName("an ice door never takes a random tick, so warmth and light can never melt it")
  void anIceDoorNeverMelts() {
    final DoorDefinition ice =
        ModDoors.DEFINITIONS.stream()
            .filter(declared -> declared.name().equals("ice_door"))
            .findFirst()
            .orElseThrow();
    final RegisteredDoor door = new DoorRegistrar(new RecordingDoorRegistrations()).register(ice);

    assertFalse(door.block().getDefaultState().hasRandomTicks());
  }
}
