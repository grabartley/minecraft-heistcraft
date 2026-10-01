package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonPrimitive;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.util.stream.Stream;
import net.minecraft.block.BlockSetType;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class ModBlockSetTypesTest {

  @Test
  @DisplayName("the glass door set sounds like glass but opens and closes like oak")
  void glassDoorSoundsLikeGlassAndSwingsLikeOak() {
    final BlockSetType glass = ModBlockSetTypes.GLASS_DOOR;

    assertEquals(BlockSoundGroup.GLASS, glass.soundType());
    assertEquals(BlockSetType.OAK.doorOpen(), glass.doorOpen());
    assertEquals(BlockSetType.OAK.doorClose(), glass.doorClose());
    assertEquals(BlockSetType.OAK.canOpenByHand(), glass.canOpenByHand());
  }

  @Test
  @DisplayName("the doorbell set sounds like copper and ignores arrows, so only a press rings it")
  void doorbellSoundsLikeCopperAndIgnoresArrows() {
    final BlockSetType doorbell = ModBlockSetTypes.DOORBELL;

    assertEquals(BlockSoundGroup.COPPER, doorbell.soundType());
    assertFalse(doorbell.canButtonBeActivatedByArrows());
  }

  @Test
  @DisplayName(
      "the roller shutter set clanks like an iron trapdoor, opens by hand, and ignores wind charges")
  void rollerShutterClanksLikeAnIronTrapdoorAndOpensByHand() {
    final BlockSetType shutter = ModBlockSetTypes.ROLLER_SHUTTER;

    assertEquals(BlockSoundGroup.METAL, shutter.soundType());
    assertEquals(BlockSetType.IRON.trapdoorOpen(), shutter.doorOpen());
    assertEquals(BlockSetType.IRON.trapdoorClose(), shutter.doorClose());
    assertTrue(shutter.canOpenByHand());
    assertFalse(shutter.canOpenByWindCharge());
  }

  @Test
  @DisplayName("the amethyst door set chimes as it opens and closes and opens by hand")
  void amethystDoorChimesBothWays() {
    final BlockSetType amethyst = ModBlockSetTypes.AMETHYST_DOOR;

    assertEquals(BlockSoundGroup.AMETHYST_BLOCK, amethyst.soundType());
    assertEquals(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, amethyst.doorOpen());
    assertEquals(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, amethyst.doorClose());
    assertTrue(amethyst.canOpenByHand());
  }

  @Test
  @DisplayName("the sculk door set makes no sound opening or closing but still sounds like sculk")
  void sculkDoorOpensAndClosesSilently() {
    final BlockSetType sculk = ModBlockSetTypes.SCULK_DOOR;

    assertEquals(BlockSoundGroup.SCULK, sculk.soundType());
    assertEquals(SoundEvents.INTENTIONALLY_EMPTY, sculk.doorOpen());
    assertEquals(SoundEvents.INTENTIONALLY_EMPTY, sculk.doorClose());
    assertTrue(sculk.canOpenByHand());
  }

  private static Stream<Arguments> borrowedDoorSounds() {
    return Stream.of(
        Arguments.of(
            ModBlockSetTypes.TUFF_BRICK_DOOR,
            BlockSoundGroup.TUFF_BRICKS,
            SoundEvents.BLOCK_COPPER_DOOR_OPEN,
            SoundEvents.BLOCK_COPPER_DOOR_CLOSE),
        Arguments.of(
            ModBlockSetTypes.GILDED_BLACKSTONE_DOOR,
            BlockSoundGroup.GILDED_BLACKSTONE,
            BlockSetType.STONE.doorOpen(),
            BlockSetType.STONE.doorClose()),
        Arguments.of(
            ModBlockSetTypes.MUSHROOM_DOOR,
            BlockSoundGroup.WOOD,
            BlockSetType.CRIMSON.doorOpen(),
            BlockSetType.CRIMSON.doorClose()),
        Arguments.of(
            ModBlockSetTypes.BONE_DOOR,
            BlockSoundGroup.BONE,
            SoundEvents.BLOCK_BAMBOO_WOOD_DOOR_OPEN,
            SoundEvents.BLOCK_BAMBOO_WOOD_DOOR_CLOSE));
  }

  @ParameterizedTest
  @MethodSource("borrowedDoorSounds")
  @DisplayName("a style steps like its block, swings with a vanilla door sound, and opens by hand")
  void stylesBorrowAVanillaDoorSound(
      final BlockSetType set,
      final BlockSoundGroup sounds,
      final SoundEvent open,
      final SoundEvent close) {
    assertEquals(sounds, set.soundType());
    assertEquals(open, set.doorOpen());
    assertEquals(close, set.doorClose());
    assertTrue(set.canOpenByHand());
  }

  private static Stream<Arguments> named() {
    return Stream.of(
        Arguments.of("more-doors:glass_door", ModBlockSetTypes.GLASS_DOOR),
        Arguments.of("more-doors:doorbell", ModBlockSetTypes.DOORBELL),
        Arguments.of("more-doors:roller_shutter", ModBlockSetTypes.ROLLER_SHUTTER),
        Arguments.of("more-doors:tuff_brick_door", ModBlockSetTypes.TUFF_BRICK_DOOR),
        Arguments.of("more-doors:gilded_blackstone_door", ModBlockSetTypes.GILDED_BLACKSTONE_DOOR),
        Arguments.of("more-doors:bone_door", ModBlockSetTypes.BONE_DOOR),
        Arguments.of("more-doors:mushroom_door", ModBlockSetTypes.MUSHROOM_DOOR),
        Arguments.of("more-doors:amethyst_door", ModBlockSetTypes.AMETHYST_DOOR),
        Arguments.of("more-doors:sculk_door", ModBlockSetTypes.SCULK_DOOR));
  }

  @ParameterizedTest
  @MethodSource("named")
  @DisplayName("each set type resolves by name, so a block codec can read it back")
  void eachSetTypeResolvesByName(final String name, final BlockSetType expected) {
    assertSame(
        expected, BlockSetType.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(name)).getOrThrow());
  }
}
