package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.sound.BlockSoundGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorSettingsTest {

  private static List<Arguments> families() {
    return List.of(
        Arguments.of(
            "glass",
            DoorSettings.glass(MapColor.OAK_TAN),
            BlockSoundGroup.GLASS,
            DoorSettings.GLASS_STRENGTH,
            false,
            false),
        Arguments.of(
            "wood",
            DoorSettings.wood(MapColor.SPRUCE_BROWN, DoorSettings.WOOD_STRENGTH),
            BlockSoundGroup.WOOD,
            DoorSettings.WOOD_STRENGTH,
            false,
            true),
        Arguments.of(
            "cherry",
            DoorSettings.cherry(MapColor.TERRACOTTA_WHITE, DoorSettings.LIGHT_WOOD_STRENGTH),
            BlockSoundGroup.CHERRY_WOOD,
            DoorSettings.LIGHT_WOOD_STRENGTH,
            false,
            true),
        Arguments.of(
            "stone",
            DoorSettings.stone(MapColor.DEEPSLATE_GRAY),
            BlockSoundGroup.STONE,
            DoorSettings.STONE_STRENGTH,
            true,
            false),
        Arguments.of(
            "tuff brick",
            DoorSettings.stone(MapColor.TERRACOTTA_GRAY, BlockSoundGroup.TUFF_BRICKS),
            BlockSoundGroup.TUFF_BRICKS,
            DoorSettings.STONE_STRENGTH,
            true,
            false),
        Arguments.of(
            "wool",
            DoorSettings.wool(MapColor.WHITE),
            BlockSoundGroup.WOOL,
            DoorSettings.WOOL_STRENGTH,
            false,
            true),
        Arguments.of(
            "vault",
            DoorSettings.metal(MapColor.IRON_GRAY, BlockSoundGroup.VAULT),
            BlockSoundGroup.VAULT,
            DoorSettings.METAL_STRENGTH,
            true,
            false),
        Arguments.of(
            "metal",
            DoorSettings.metal(MapColor.GOLD),
            BlockSoundGroup.METAL,
            DoorSettings.METAL_STRENGTH,
            true,
            false));
  }

  @ParameterizedTest(name = "{0} doors")
  @MethodSource("families")
  @DisplayName("each family carries the sounds, strength, tool need, and burnability it implies")
  void eachFamilyCarriesItsMaterialTraits(
      final String family,
      final Supplier<AbstractBlock.Settings> settings,
      final BlockSoundGroup sounds,
      final float strength,
      final boolean requiresTool,
      final boolean burnable) {
    final BlockState state = new Block(settings.get()).getDefaultState();

    assertEquals(sounds, state.getSoundGroup(), family + " should sound like its material");
    assertEquals(
        strength, state.getBlock().getBlastResistance(), family + " should resist by its strength");
    assertEquals(requiresTool, state.isToolRequired(), family + " tool requirement");
    assertEquals(burnable, state.isBurnable(), family + " burnability");
  }

  @ParameterizedTest(name = "{0} doors")
  @MethodSource("families")
  @DisplayName("every family is see-through enough to render a door and is destroyed by pistons")
  void everyFamilyIsNonOpaqueAndPistonDestructible(
      final String family, final Supplier<AbstractBlock.Settings> settings) {
    final BlockState state = new Block(settings.get()).getDefaultState();

    assertFalse(state.isOpaque(), family + " must be non-opaque for a door model to render");
    assertEquals(
        PistonBehavior.DESTROY,
        state.getPistonBehavior(),
        family + " should break rather than ride a piston");
  }

  @Test
  @DisplayName(
      "a supplier hands out a fresh settings instance, since blocks mutate the one they get")
  void eachCallYieldsItsOwnSettingsInstance() {
    final Supplier<AbstractBlock.Settings> settings = DoorSettings.metal(MapColor.IRON_GRAY);

    assertNotSame(settings.get(), settings.get());
  }

  @Test
  @DisplayName("the declared map colour reaches the block")
  void theDeclaredMapColourReachesTheBlock() {
    final Block block = new Block(DoorSettings.stone(MapColor.OFF_WHITE).get());

    assertTrue(block.getDefaultMapColor() == MapColor.OFF_WHITE, "map colour should survive");
  }
}
