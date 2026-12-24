package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class RewardArtAssetsTest {

  private static final Path ASSETS =
      DoorStyleResources.RESOURCE_ROOT.resolve("assets").resolve(HeistCraft.MOD_ID);
  private static final Path TEXTURES = ASSETS.resolve("textures");
  private static final String IMAGE = ".png";

  @ParameterizedTest(name = "{0} has {2} frames of {1}")
  @CsvSource({
    "emblem_ghost, 48, 16",
    "emblem_con, 48, 16",
    "emblem_loud, 48, 16",
    "emblem_ghost_gold, 48, 12",
    "emblem_con_gold, 48, 12",
    "emblem_loud_gold, 48, 12",
    "ring, 64, 16",
    "sparks, 64, 20",
    "coin, 16, 6"
  })
  @DisplayName("each animated strip holds whole frames, one above the other")
  void stripsHoldWholeFrames(final String name, final int size, final int frames)
      throws IOException {
    final BufferedImage strip = read("gui/reward/" + name);
    assertEquals(size, strip.getWidth());
    assertEquals(size * frames, strip.getHeight());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"ghost", "con", "loud"})
  @DisplayName("an emblem turns gold without moving: its finished shape is the gold one's shape")
  void goldKeepsTheShape(final String approach) throws IOException {
    final BufferedImage drawn = read("gui/reward/emblem_" + approach);
    final BufferedImage gold = read("gui/reward/emblem_" + approach + "_gold");
    final int size = drawn.getWidth();
    for (int y = 0; y < size; y++) {
      for (int x = 0; x < size; x++) {
        assertEquals(
            alpha(drawn, x, drawn.getHeight() - size + y),
            alpha(gold, x, gold.getHeight() - size + y),
            x + ", " + y);
      }
    }
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"banner", "notice", "loot_frame", "tally"})
  @DisplayName("each stretching sprite says its own size")
  void stretchingSpritesMatchTheirSize(final String name) throws IOException {
    final Path file = TEXTURES.resolve("gui/sprites/reward").resolve(name + IMAGE + ".mcmeta");
    final JsonObject scaling =
        JsonParser.parseString(Files.readString(file))
            .getAsJsonObject()
            .getAsJsonObject("gui")
            .getAsJsonObject("scaling");
    final BufferedImage sprite = read("gui/sprites/reward/" + name);
    assertEquals(sprite.getWidth(), scaling.get("width").getAsInt());
    assertEquals(sprite.getHeight(), scaling.get("height").getAsInt());
  }

  private static int alpha(final BufferedImage image, final int x, final int y) {
    return image.getRGB(x, y) >>> 24;
  }

  private static BufferedImage read(final String name) throws IOException {
    return ImageIO.read(TEXTURES.resolve(name + IMAGE).toFile());
  }
}
