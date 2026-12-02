package com.grahambartley.heistcraft.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Locale;
import net.minecraft.sound.BlockSoundGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class KnockMaterialTest {

  private static List<Arguments> doorSounds() {
    return List.of(
        Arguments.of("oak and every overworld wood", BlockSoundGroup.WOOD, KnockMaterial.WOOD),
        Arguments.of("crimson and warped", BlockSoundGroup.NETHER_WOOD, KnockMaterial.WOOD),
        Arguments.of("bamboo", BlockSoundGroup.BAMBOO_WOOD, KnockMaterial.WOOD),
        Arguments.of("cherry", BlockSoundGroup.CHERRY_WOOD, KnockMaterial.WOOD),
        Arguments.of("iron, gold, netherite, barred", BlockSoundGroup.METAL, KnockMaterial.METAL),
        Arguments.of("copper and its weathered forms", BlockSoundGroup.COPPER, KnockMaterial.METAL),
        Arguments.of("glass", BlockSoundGroup.GLASS, KnockMaterial.GLASS),
        Arguments.of("deepslate and quartz", BlockSoundGroup.STONE, KnockMaterial.STONE),
        Arguments.of("polished deepslate", BlockSoundGroup.POLISHED_DEEPSLATE, KnockMaterial.STONE),
        Arguments.of("tuff bricks", BlockSoundGroup.TUFF_BRICKS, KnockMaterial.STONE),
        Arguments.of("gilded blackstone", BlockSoundGroup.GILDED_BLACKSTONE, KnockMaterial.STONE),
        Arguments.of("bone", BlockSoundGroup.BONE, KnockMaterial.STONE),
        Arguments.of("amethyst", BlockSoundGroup.AMETHYST_BLOCK, KnockMaterial.AMETHYST),
        Arguments.of("amethyst clusters", BlockSoundGroup.AMETHYST_CLUSTER, KnockMaterial.AMETHYST),
        Arguments.of("sculk", BlockSoundGroup.SCULK, KnockMaterial.MUFFLED),
        Arguments.of("a sculk sensor", BlockSoundGroup.SCULK_SENSOR, KnockMaterial.MUFFLED),
        Arguments.of("a curtain", BlockSoundGroup.WOOL, KnockMaterial.MUFFLED),
        Arguments.of("an unknown modded material", BlockSoundGroup.MOSS_BLOCK, KnockMaterial.WOOD));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("doorSounds")
  @DisplayName("a door knocks with the material its sounds belong to, and wood when unsure")
  void aDoorKnocksLikeItsMaterial(
      final String doors, final BlockSoundGroup sounds, final KnockMaterial expected) {
    assertEquals(expected, KnockMaterial.of(sounds));
  }

  @ParameterizedTest
  @EnumSource(KnockMaterial.class)
  @DisplayName("each material names its own knock sound")
  void eachMaterialNamesItsOwnSound(final KnockMaterial material) {
    assertEquals(
        "block.door.knock." + material.name().toLowerCase(Locale.ROOT), material.soundName());
  }
}
