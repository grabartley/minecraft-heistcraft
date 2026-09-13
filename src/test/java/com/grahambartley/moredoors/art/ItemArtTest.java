package com.grahambartley.moredoors.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ItemArtTest {

  private static List<String> authored() throws IOException {
    return ItemArt.authored();
  }

  @Test
  @DisplayName("the item art directory is where the sprite sources actually live")
  void theItemArtDirectoryHoldsSpriteSources() throws IOException {
    assertFalse(ItemArt.authored().isEmpty(), ItemArt.SOURCE_ROOT + " holds no sprite sources");
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("authored")
  @DisplayName("an authored item sprite ships a texture that still matches its text source")
  void anAuthoredSpriteShipsATextureMatchingItsSource(final String name) throws IOException {
    final Optional<String> mismatch = new ItemArt(name).sprite().firstMismatch();

    assertTrue(mismatch.isEmpty(), mismatch.orElse(""));
  }

  @Test
  @DisplayName("no shipped item texture is missing the text source it should have been built from")
  void noShippedTextureIsMissingItsSource() throws IOException {
    assertEquals(
        ItemArt.authored(),
        ItemArt.shippedNames(),
        "the sprite sources under "
            + ItemArt.SOURCE_ROOT
            + " and the textures under "
            + ItemArt.SHIPPED_ROOT
            + " have drifted apart");
  }
}
