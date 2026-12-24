package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkillSpriteAssetsTest {

  private static final Path GUI = Path.of("src/main/resources/assets/heistcraft/textures/gui");
  private static final Path SPRITES = GUI.resolve("sprites/skill");
  private static final String SUFFIX = ".png";

  @ParameterizedTest
  @CsvSource({
    "24, learned available locked",
    "22, slot empty_slot lifted_slot target_slot",
    "16, cooldown",
    "4, pip empty_pip"
  })
  @DisplayName("sprites drawn at one size are drawn at their own")
  void fixedSizes(final int size, final String names) throws IOException {
    for (final String name : names.split(" ")) {
      assertSize(size, size, SPRITES.resolve(name + SUFFIX));
    }
  }

  @Test
  @DisplayName("the page sign fits over one slot and the point is an icon")
  void signAndPoint() throws IOException {
    assertSize(22, 9, SPRITES.resolve("page_sign.png"));
    assertSize(16, 16, GUI.resolve("skill/point.png"));
  }

  @Test
  @DisplayName("sprites that stretch say how, and only those")
  void stretching() throws IOException {
    assertEquals(
        Set.of(
            "panel",
            "header",
            "tooltip",
            "experience",
            "experience_bar",
            "scroller",
            "scroller_hovered",
            "scroller_track",
            "tab",
            "tab_hovered",
            "tab_selected",
            "chalk_across",
            "chalk_down",
            "faint_chalk_across",
            "faint_chalk_down"),
        names(SUFFIX + ".mcmeta"));
  }

  private static Set<String> names(final String suffix) throws IOException {
    final Set<String> found = new TreeSet<>();
    try (Stream<Path> files = Files.list(SPRITES)) {
      files
          .map(file -> file.getFileName().toString())
          .filter(name -> name.endsWith(suffix))
          .forEach(name -> found.add(name.replace(suffix, "")));
    }
    return found;
  }

  private static void assertSize(final int width, final int height, final Path file)
      throws IOException {
    final BufferedImage image = ImageIO.read(file.toFile());
    assertEquals(width + "x" + height, image.getWidth() + "x" + image.getHeight(), file.toString());
  }
}
