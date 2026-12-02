package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonPrimitive;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.mojang.serialization.JsonOps;
import java.util.stream.Stream;
import net.minecraft.block.BlockSetType;
import net.minecraft.sound.BlockSoundGroup;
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
  @DisplayName("the glass door set sounds like glass and opens and closes on its own sounds")
  void glassDoorSoundsLikeGlassAndSwingsLikeOak() {
    final BlockSetType glass = ModBlockSetTypes.GLASS_DOOR;

    assertEquals(BlockSoundGroup.GLASS, glass.soundType());
    assertEquals(DoorSoundEvents.GLASS_DOOR_OPEN, glass.doorOpen());
    assertEquals(DoorSoundEvents.GLASS_DOOR_CLOSE, glass.doorClose());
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

  private static Stream<Arguments> borrowedBehaviour() {
    return Stream.of(
        Arguments.of(ModBlockSetTypes.GLASS_DOOR, BlockSetType.OAK),
        Arguments.of(ModBlockSetTypes.TUFF_BRICK_DOOR, BlockSetType.STONE),
        Arguments.of(ModBlockSetTypes.GILDED_BLACKSTONE_DOOR, BlockSetType.STONE),
        Arguments.of(ModBlockSetTypes.BONE_DOOR, BlockSetType.STONE),
        Arguments.of(ModBlockSetTypes.MUSHROOM_DOOR, BlockSetType.CRIMSON),
        Arguments.of(ModBlockSetTypes.AMETHYST_DOOR, BlockSetType.STONE),
        Arguments.of(ModBlockSetTypes.SCULK_DOOR, BlockSetType.STONE),
        Arguments.of(ModBlockSetTypes.CURTAIN_DOOR, BlockSetType.OAK),
        Arguments.of(ModBlockSetTypes.AUTOMATIC_DOOR, BlockSetType.IRON));
  }

  @ParameterizedTest
  @MethodSource("borrowedBehaviour")
  @DisplayName("a door set behaves exactly like the vanilla set it borrows, apart from its sounds")
  void aDoorSetBehavesLikeTheSetItBorrows(final BlockSetType set, final BlockSetType behaviour) {
    assertEquals(behaviour.canOpenByHand(), set.canOpenByHand());
    assertEquals(behaviour.canOpenByWindCharge(), set.canOpenByWindCharge());
    assertEquals(behaviour.canButtonBeActivatedByArrows(), set.canButtonBeActivatedByArrows());
    assertEquals(behaviour.pressurePlateSensitivity(), set.pressurePlateSensitivity());
    assertEquals(behaviour.trapdoorOpen(), set.trapdoorOpen());
    assertEquals(behaviour.trapdoorClose(), set.trapdoorClose());
    assertEquals(behaviour.pressurePlateClickOn(), set.pressurePlateClickOn());
    assertEquals(behaviour.pressurePlateClickOff(), set.pressurePlateClickOff());
    assertEquals(behaviour.buttonClickOn(), set.buttonClickOn());
    assertEquals(behaviour.buttonClickOff(), set.buttonClickOff());
  }

  private static Stream<Arguments> named() {
    return Stream.of(
        Arguments.of("heistcraft:glass_door", ModBlockSetTypes.GLASS_DOOR),
        Arguments.of("heistcraft:doorbell", ModBlockSetTypes.DOORBELL),
        Arguments.of("heistcraft:roller_shutter", ModBlockSetTypes.ROLLER_SHUTTER),
        Arguments.of("heistcraft:tuff_brick_door", ModBlockSetTypes.TUFF_BRICK_DOOR),
        Arguments.of("heistcraft:gilded_blackstone_door", ModBlockSetTypes.GILDED_BLACKSTONE_DOOR),
        Arguments.of("heistcraft:bone_door", ModBlockSetTypes.BONE_DOOR),
        Arguments.of("heistcraft:mushroom_door", ModBlockSetTypes.MUSHROOM_DOOR),
        Arguments.of("heistcraft:amethyst_door", ModBlockSetTypes.AMETHYST_DOOR),
        Arguments.of("heistcraft:sculk_door", ModBlockSetTypes.SCULK_DOOR),
        Arguments.of("heistcraft:curtain_door", ModBlockSetTypes.CURTAIN_DOOR),
        Arguments.of("heistcraft:automatic_door", ModBlockSetTypes.AUTOMATIC_DOOR),
        Arguments.of("heistcraft:vault_door", ModBlockSetTypes.VAULT_DOOR),
        Arguments.of("heistcraft:drawbridge", ModBlockSetTypes.DRAWBRIDGE));
  }

  @ParameterizedTest
  @MethodSource("named")
  @DisplayName("each set type resolves by name, so a block codec can read it back")
  void eachSetTypeResolvesByName(final String name, final BlockSetType expected) {
    assertSame(
        expected, BlockSetType.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(name)).getOrThrow());
  }

  @Test
  @DisplayName("a curtain rustles like cloth and is stepped on like wool")
  void aCurtainRustlesLikeCloth() {
    assertSame(BlockSoundGroup.WOOL, ModBlockSetTypes.CURTAIN_DOOR.soundType());
    assertSame(SoundEvents.ITEM_BUNDLE_REMOVE_ONE, ModBlockSetTypes.CURTAIN_DOOR.doorOpen());
    assertSame(SoundEvents.ITEM_BUNDLE_INSERT, ModBlockSetTypes.CURTAIN_DOOR.doorClose());
  }

  @Test
  @DisplayName("an automatic door slides on a shutter's motor and sounds like glass underfoot")
  void anAutomaticDoorSlidesOnAMotor() {
    assertSame(BlockSoundGroup.GLASS, ModBlockSetTypes.AUTOMATIC_DOOR.soundType());
    assertSame(SoundEvents.BLOCK_VAULT_OPEN_SHUTTER, ModBlockSetTypes.AUTOMATIC_DOOR.doorOpen());
    assertSame(SoundEvents.BLOCK_VAULT_CLOSE_SHUTTER, ModBlockSetTypes.AUTOMATIC_DOOR.doorClose());
  }

  @Test
  @DisplayName("a vault door sounds like a trial vault, opens by hand, and ignores wind charges")
  void aVaultDoorSoundsLikeAVault() {
    assertSame(BlockSoundGroup.VAULT, ModBlockSetTypes.VAULT_DOOR.soundType());
    assertSame(SoundEvents.BLOCK_VAULT_ACTIVATE, ModBlockSetTypes.VAULT_DOOR.doorOpen());
    assertSame(SoundEvents.BLOCK_VAULT_DEACTIVATE, ModBlockSetTypes.VAULT_DOOR.doorClose());
    assertTrue(ModBlockSetTypes.VAULT_DOOR.canOpenByHand());
    assertFalse(ModBlockSetTypes.VAULT_DOOR.canOpenByWindCharge());
  }

  @Test
  @DisplayName("a drawbridge rattles its chains, sounds like wood, and opens by hand")
  void aDrawbridgeRattlesItsChains() {
    assertSame(BlockSoundGroup.WOOD, ModBlockSetTypes.DRAWBRIDGE.soundType());
    assertSame(SoundEvents.BLOCK_CHAIN_BREAK, ModBlockSetTypes.DRAWBRIDGE.doorOpen());
    assertSame(SoundEvents.BLOCK_CHAIN_PLACE, ModBlockSetTypes.DRAWBRIDGE.doorClose());
    assertTrue(ModBlockSetTypes.DRAWBRIDGE.canOpenByHand());
    assertFalse(ModBlockSetTypes.DRAWBRIDGE.canOpenByWindCharge());
  }
}
