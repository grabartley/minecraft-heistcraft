package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class GateLeverPoseTest {

  private static final Path BLOCK_STATE =
      Path.of("src/main/resources/assets/heistcraft/blockstates/gate_lever.json");

  private static Stream<Arguments> mountings() {
    return Arrays.stream(BlockFace.values())
        .flatMap(
            face ->
                Stream.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
                    .map(facing -> Arguments.of(face, facing)));
  }

  @ParameterizedTest(name = "{0} {1}")
  @MethodSource("mountings")
  @DisplayName("the handle turns the same way the block model does")
  void matchesTheBlockState(final BlockFace face, final Direction facing) throws IOException {
    final JsonObject variant =
        JsonParser.parseString(Files.readString(BLOCK_STATE))
            .getAsJsonObject()
            .getAsJsonObject("variants")
            .getAsJsonObject(
                "face=%s,facing=%s"
                    .formatted(face.asString(), facing.getName().toLowerCase(Locale.ROOT)));

    assertEquals(variant.has("x") ? variant.get("x").getAsInt() : 0, GateLeverPose.xDegrees(face));
    assertEquals(
        variant.has("y") ? variant.get("y").getAsInt() : 0, GateLeverPose.yDegrees(face, facing));
  }
}
