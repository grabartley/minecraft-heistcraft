package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultFootingTest {

  private static final int SEA = 31;
  private static final BlockBox HALL = new BlockBox(0, 20, 0, 20, 60, 20);
  private static final VaultFooting LAVA =
      new VaultFooting(
          SEA,
          Blocks.LAVA,
          24,
          Optional.of(new VaultFooting.Body(List.of("/landing_"), Optional.empty())));

  private static BlockState sea(final int y) {
    return y <= SEA ? Blocks.LAVA.getDefaultState() : Blocks.AIR.getDefaultState();
  }

  private static VaultColumns rockAt(final int rockX, final int rockY, final int rockZ) {
    return (x, y, z) ->
        x == rockX && y == rockY && z == rockZ ? Blocks.NETHERRACK.getDefaultState() : sea(y);
  }

  @Test
  @DisplayName("a piece over open sea stands")
  void openSea() {
    assertEquals(true, LAVA.standsOver(HALL, (x, y, z) -> sea(y)));
  }

  @ParameterizedTest
  @CsvSource({"20,20,false", "0,0,false", "8,12,false", "9,12,true"})
  @DisplayName("rock rising through the sea under any sampled column refuses the piece")
  void rockThroughTheSea(final int rockX, final int rockZ, final boolean stands) {
    assertEquals(stands, LAVA.standsOver(HALL, rockAt(rockX, SEA, rockZ)));
  }

  @Test
  @DisplayName("rock hanging over the sea is not rock rising from it")
  void hangingRock() {
    assertEquals(true, LAVA.standsOver(HALL, rockAt(20, 45, 20)));
  }

  @Test
  @DisplayName("the data form names the sea, its reach and the shore pieces")
  void codec() {
    assertEquals(
        LAVA,
        VaultFooting.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"y\": 31, \"block\": \"minecraft:lava\", \"reach\": 24,"
                        + " \"body\": {\"shore\": [\"/landing_\"]}}"))
            .getOrThrow());
  }

  @Test
  @DisplayName("the data form shapes the basin the body stands in")
  void basinCodec() {
    assertEquals(
        Optional.of(new VaultBasinPlan.Shape(3, 6, 4, 8, 3)),
        VaultFooting.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"y\": 31, \"block\": \"minecraft:lava\", \"body\": {\"basin\":"
                        + " {\"margin\": 3, \"spread\": 6, \"depth\": 4, \"headroom\": 8,"
                        + " \"shore_gap\": 3}}}"))
            .getOrThrow()
            .body()
            .orElseThrow()
            .basin());
  }

  @Test
  @DisplayName("no basin is laid without one in the data, or with no body piece to hold")
  void noBasin() {
    assertEquals(Optional.empty(), LAVA.basinUnder(List.of(), 1L));
    assertEquals(
        Optional.empty(),
        new VaultFooting(
                SEA,
                Blocks.LAVA,
                24,
                Optional.of(
                    new VaultFooting.Body(
                        List.of(), Optional.of(new VaultBasinPlan.Shape(3, 6, 4, 8, 3)))))
            .basinUnder(List.of(), 1L));
  }

  @Test
  @DisplayName("a footing without a body is only sampled around its centre")
  void noBody() {
    assertEquals(
        Optional.empty(),
        VaultFooting.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"y\": 44, \"block\": \"minecraft:stone\"}"))
            .getOrThrow()
            .body());
  }
}
