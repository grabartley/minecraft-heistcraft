package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MinecraftBootstrapExtensionTest {

  static Stream<Arguments> vanillaItems() {
    return Stream.of(
        Arguments.of(Items.IRON_INGOT, "iron_ingot"),
        Arguments.of(Items.EMERALD, "emerald"),
        Arguments.of(Items.OAK_DOOR, "oak_door"));
  }

  @ParameterizedTest(name = "{1}")
  @MethodSource("vanillaItems")
  @DisplayName("a real stack of a vanilla item can be built")
  void buildsARealStackOfAVanillaItem(final Item item, final String path) {
    final ItemStack stack = new ItemStack(item, 3);

    assertSame(item, stack.getItem());
    assertEquals(3, stack.getCount());
    assertEquals(Identifier.ofVanilla(path), Registries.ITEM.getId(item));
  }

  @Test
  @DisplayName("vanilla entity types and blocks are registered")
  void loadsVanillaEntityTypesAndBlocks() {
    assertEquals(Identifier.ofVanilla("villager"), EntityType.getId(EntityType.VILLAGER));
    assertEquals(Identifier.ofVanilla("iron_door"), Registries.BLOCK.getId(Blocks.IRON_DOOR));
    assertTrue(Registries.ENTITY_TYPE.containsId(Identifier.ofVanilla("pillager")));
  }
}
