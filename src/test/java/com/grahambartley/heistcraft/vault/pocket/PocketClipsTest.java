package com.grahambartley.heistcraft.vault.pocket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipPlay;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PocketClipsTest {

  @Test
  @DisplayName("the main hand reaches when it is free, and the other hand when it is not")
  void theFreeHandReaches() {
    final ClipPlay free = PocketClips.reaching(true);
    assertEquals(PocketClips.MAIN_HAND, free.clip());
    assertEquals(ClipHand.MAIN, free.hand());
    final ClipPlay full = PocketClips.reaching(false);
    assertEquals(PocketClips.OFF_HAND, full.clip());
    assertEquals(ClipHand.OFF, full.hand());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("each reach is held, known as a reach, and ships for both views")
  void eachReachShips(final boolean mainHandFree) throws IOException {
    final ClipPlay play = PocketClips.reaching(mainHandFree);
    assertTrue(play.held());
    assertTrue(PocketClips.isOne(play.clip()));
    final JsonObject clips = shipped(play.clip());
    assertTrue(clips.has(play.clip().name()));
    assertTrue(clips.has(play.clip().name() + ".first_person"));
  }

  @Test
  @DisplayName("another clip is not a reach")
  void othersAreNot() {
    assertFalse(PocketClips.isOne(new Clip(PocketClips.MAIN_HAND.set(), "something_else")));
  }

  private static JsonObject shipped(final Clip clip) throws IOException {
    final String path = "/assets/" + clip.file().getNamespace() + "/" + clip.file().getPath();
    try (InputStream file = PocketClipsTest.class.getResourceAsStream(path)) {
      assertNotNull(file, path);
      return JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8))
          .getAsJsonObject()
          .getAsJsonObject("animations");
    }
  }
}
