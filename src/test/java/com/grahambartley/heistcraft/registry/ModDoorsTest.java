package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.knock.KnockMaterial;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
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
        Arguments.of("mushroom_door", BlockSoundGroup.WOOD),
        Arguments.of("amethyst_door", BlockSoundGroup.AMETHYST_BLOCK),
        Arguments.of("sculk_door", BlockSoundGroup.SCULK),
        Arguments.of("wrought_iron_door", BlockSoundGroup.METAL),
        Arguments.of("keep_door", BlockSoundGroup.WOOD),
        Arguments.of("curtain_door", BlockSoundGroup.WOOL),
        Arguments.of("automatic_door", BlockSoundGroup.GLASS),
        Arguments.of("vault_door", BlockSoundGroup.VAULT),
        Arguments.of("drawbridge_door", BlockSoundGroup.WOOD));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("materialSounds")
  @DisplayName("a door breaks and steps like its material, not like the door it opens like")
  void aDoorSoundsLikeItsMaterial(final String style, final BlockSoundGroup expected) {
    final RegisteredDoor door =
        new DoorRegistrar(new RecordingDoorRegistrations()).register(definitionNamed(style));

    assertEquals(expected, door.block().getDefaultState().getSoundGroup());
  }

  private static Map<KnockMaterial, Set<String>> stylesByKnock() {
    return Map.ofEntries(
        Map.entry(
            KnockMaterial.WOOD,
            Set.of(
                "windowed_door",
                "barn_door",
                "screen_door",
                "keep_door",
                "porthole_door",
                "mushroom_door",
                "bookshelf_door",
                "dutch_door",
                "pet_door",
                "saloon_door",
                "shoji_door",
                "drawbridge_door")),
        Map.entry(
            KnockMaterial.METAL,
            Set.of(
                "gold_door",
                "netherite_door",
                "barred_door",
                "wrought_iron_door",
                "portcullis_door",
                "roller_shutter_door",
                "vault_door")),
        Map.entry(
            KnockMaterial.GLASS,
            Set.of("glass_door", "ice_door", "stained_glass_door", "automatic_door")),
        Map.entry(
            KnockMaterial.STONE,
            Set.of(
                "deepslate_door",
                "quartz_door",
                "tuff_brick_door",
                "sandstone_door",
                "prismarine_door",
                "purpur_door",
                "gilded_blackstone_door",
                "bone_door",
                "camouflage_door")),
        Map.entry(KnockMaterial.AMETHYST, Set.of("amethyst_door")),
        Map.entry(KnockMaterial.MUFFLED, Set.of("sculk_door", "curtain_door")));
  }

  @Test
  @DisplayName("every style knocks like the material it is made of")
  void everyStyleKnocksLikeItsMaterial() {
    final DoorRegistrar registrar = new DoorRegistrar(new RecordingDoorRegistrations());

    final Map<KnockMaterial, Set<String>> knocks =
        ModDoors.DEFINITIONS.stream()
            .collect(
                Collectors.groupingBy(
                    style ->
                        KnockMaterial.of(
                            registrar.register(style).block().getDefaultState().getSoundGroup()),
                    Collectors.mapping(DoorDefinition::name, Collectors.toSet())));

    assertEquals(stylesByKnock(), knocks);
  }

  private static DoorDefinition definitionNamed(final String style) {
    return ModDoors.DEFINITIONS.stream()
        .filter(declared -> declared.name().equals(style))
        .findFirst()
        .orElseThrow();
  }
}
