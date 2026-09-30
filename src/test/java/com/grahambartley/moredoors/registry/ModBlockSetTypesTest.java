package com.grahambartley.moredoors.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.google.gson.JsonPrimitive;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import net.minecraft.block.BlockSetType;
import net.minecraft.sound.BlockSoundGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

  @ParameterizedTest
  @ValueSource(strings = {"more-doors:glass_door", "more-doors:doorbell"})
  @DisplayName("each set type resolves by name, so a block codec can read it back")
  void eachSetTypeResolvesByName(final String name) {
    final BlockSetType expected =
        name.endsWith("glass_door") ? ModBlockSetTypes.GLASS_DOOR : ModBlockSetTypes.DOORBELL;

    assertSame(
        expected, BlockSetType.CODEC.parse(JsonOps.INSTANCE, new JsonPrimitive(name)).getOrThrow());
  }
}
