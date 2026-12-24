package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BlockShapesTest {

  @ParameterizedTest
  @CsvSource({
    "minecraft:stone,16",
    "minecraft:oak_fence,24",
    "minecraft:cobblestone_wall,24",
    "minecraft:red_carpet,1",
    "minecraft:dirt_path,15",
    "minecraft:iron_bars,16"
  })
  void topsMatchTheGame(final String block, final double top) {
    assertEquals(top, BlockShapes.of(block, Map.of()).top());
  }

  @ParameterizedTest
  @CsvSource({
    "minecraft:air",
    "minecraft:water",
    "minecraft:black_wall_banner",
    "heistcraft:vault_marker",
    "heistcraft:vault_bell_pull",
    "heistcraft:twin_keyhole"
  })
  void somethingsHaveNoBody(final String block) {
    assertTrue(BlockShapes.of(block, Map.of()).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({"ordinary,11.25", "crew,11.25", "top,12.6"})
  @DisplayName("a prize chest stands taller than the other deposit boxes")
  void depositBoxes(final String kind, final double top) {
    assertEquals(top, BlockShapes.of("heistcraft:deposit_box", Map.of("kind", kind)).top());
  }

  @Test
  @DisplayName("a bottom slab is half a block and a top slab sits above it")
  void slabs() {
    assertEquals(8.0, BlockShapes.of("minecraft:stone_slab", Map.of("type", "bottom")).top());
    final BlockShape top = BlockShapes.of("minecraft:stone_slab", Map.of("type", "top"));
    assertEquals(8.0, top.minY(0));
    assertTrue(BlockShapes.of("minecraft:stone_slab", Map.of("type", "double")).isFull());
  }

  @Test
  @DisplayName("a stair is a half block with its upper half on the facing side")
  void stairs() {
    final BlockShape stair =
        BlockShapes.of("minecraft:stone_stairs", Map.of("facing", "north", "half", "bottom"));
    assertEquals(3, stair.boxes());
    assertEquals(8.0, stair.minY(1));
    assertEquals(8.0, stair.maxZ(1));
  }

  @Test
  @DisplayName("a shut door lies on the side away from its facing, and turns when open")
  void doors() {
    final BlockShape shut = BlockShapes.of("minecraft:oak_door", Map.of("facing", "north"));
    assertEquals(13.0, shut.minZ(0));
    final BlockShape open =
        BlockShapes.of(
            "minecraft:oak_door", Map.of("facing", "north", "open", "true", "hinge", "left"));
    assertEquals(3.0, open.maxX(0));
  }

  @Test
  @DisplayName("a shutter is empty until it is lowered")
  void shutter() {
    assertTrue(BlockShapes.of("heistcraft:vault_shutter", Map.of("facing", "east")).isEmpty());
    final BlockShape lowered =
        BlockShapes.of("heistcraft:vault_shutter", Map.of("facing", "east", "lowered", "true"));
    assertEquals(6.5, lowered.minX(0));
  }
}
