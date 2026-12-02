package com.grahambartley.heistcraft.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class MotionClipsTest {

  private static final String SUFFIX = ".animation.json";
  private static final int SAMPLES = 200;
  private static final double CLOSE = 1.0e-9;

  static Stream<String> shippedClips() throws IOException, URISyntaxException {
    final Path folder =
        Path.of(MotionClipsTest.class.getResource("/assets/heistcraft/animation/door").toURI());
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .map(file -> file.getFileName().toString())
          .filter(name -> name.endsWith(SUFFIX))
          .map(name -> name.substring(0, name.length() - SUFFIX.length()))
          .toList()
          .stream();
    }
  }

  @ParameterizedTest
  @MethodSource("shippedClips")
  void playsFromShutToOpenWithoutOvershootSoItCanPlayBackwards(final String name) {
    final MotionClip clip = MotionClips.named(name);

    assertEquals(0.0, clip.fractionAt(0.0), CLOSE, name + " should start shut");
    assertEquals(1.0, clip.fractionAt(1.0), CLOSE, name + " should end open");
    for (int sample = 0; sample <= SAMPLES; sample++) {
      final double fraction = clip.fractionAt((double) sample / SAMPLES);
      assertTrue(fraction >= -CLOSE && fraction <= 1.0 + CLOSE, name + " overshoots");
    }
  }

  @Test
  void aMissingClipFailsLoudly() {
    assertThrows(IllegalStateException.class, () -> MotionClips.named("no_such_door"));
  }
}
