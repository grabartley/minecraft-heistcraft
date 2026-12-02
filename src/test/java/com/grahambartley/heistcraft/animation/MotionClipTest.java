package com.grahambartley.heistcraft.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MotionClipTest {

  private static final double BLOCKBENCH_OPEN_DEGREES = -90.0;
  private static final double CLOSE = 0.0005;

  private static MotionClip sampledInBlockbench() throws IOException {
    try (Reader reader =
        new InputStreamReader(
            MotionClipTest.class.getResourceAsStream(
                "/animation/blockbench_sampled.animation.json"),
            StandardCharsets.UTF_8)) {
      return MotionClip.parse(reader);
    }
  }

  @ParameterizedTest
  @CsvSource({"0.0, 0.0", "0.1, 2.813", "0.5, -48.062", "1.0, -90.0"})
  void followsThePoseBlockbenchSamples(final double progress, final double blockbenchDegrees)
      throws IOException {
    assertEquals(
        blockbenchDegrees / BLOCKBENCH_OPEN_DEGREES,
        sampledInBlockbench().fractionAt(progress),
        CLOSE);
  }

  @Test
  void readsItsLengthFromTheClip() throws IOException {
    assertEquals(1.0f, sampledInBlockbench().seconds());
  }

  @Test
  void refusesAClipThatEndsWhereItStarts() {
    final String still =
        """
        {"animations": {"open": {"animation_length": 1.0, "bones": {"leaf": {
          "rotation": {"0.0": ["0", "0", "0"], "1.0": ["0", "0", "0"]}}}}}}
        """;

    assertThrows(IllegalArgumentException.class, () -> MotionClip.parse(new StringReader(still)));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{\"leaf\": {\"rotation\": {\"0.0\": [\"0\", \"0\", \"0\"], \"1.0\": [\"0\", \"90\", \"0\"]}},"
            + " \"flap\": {\"rotation\": {\"0.0\": [\"0\", \"0\", \"0\"], \"1.0\": [\"0\", \"0\", \"45\"]}}}",
        "{\"leaf\": {\"rotation\": {\"0.0\": [\"0\", \"0\", \"0\"], \"1.0\": [\"0\", \"90\", \"0\"]},"
            + " \"position\": {\"0.0\": [\"0\", \"0\", \"0\"], \"1.0\": [\"16\", \"0\", \"0\"]}}}"
      })
  void refusesAClipThatMovesMoreThanOneBoneOrChannel(final String bones) {
    final String clip =
        "{\"animations\": {\"open\": {\"animation_length\": 1.0, \"bones\": " + bones + "}}}";

    assertThrows(IllegalArgumentException.class, () -> MotionClip.parse(new StringReader(clip)));
  }
}
