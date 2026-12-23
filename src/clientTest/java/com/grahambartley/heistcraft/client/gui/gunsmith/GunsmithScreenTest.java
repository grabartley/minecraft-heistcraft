package com.grahambartley.heistcraft.client.gui.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import com.grahambartley.shared.menus.client.api.ChoiceListLayout;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GunsmithScreenTest {

  private static final int OUTPUT_FRAME_REACH = 21;
  private static final int PANEL_EDGE = 7;

  @Test
  @DisplayName("the list and its scroller fit between the output, the edge and the inventory")
  void listFits() {
    final ChoiceListLayout list = GunsmithScreen.CHOICES;
    assertTrue(GunsmithLayout.RESULT.x() + OUTPUT_FRAME_REACH < list.listX());
    assertTrue(list.listX() + list.listWidth() < list.scrollerX());
    assertTrue(
        list.scrollerX() + ChoiceListLayout.SCROLLER_WIDTH <= GunsmithLayout.WIDTH - PANEL_EDGE);
    assertEquals(list.listY(), list.scrollerY());
    assertTrue(list.listY() + list.listHeight() < GunsmithLayout.INVENTORY_LABEL_Y);
  }

  @Test
  @DisplayName("the shipped background is a 256 square sheet drawn exactly to the panel's size")
  void background() throws IOException {
    final BufferedImage image =
        ImageIO.read(
            Path.of("src/main/resources/assets/heistcraft")
                .resolve(GunsmithScreen.BACKGROUND.getPath())
                .toFile());
    assertEquals(256, image.getWidth());
    assertEquals(256, image.getHeight());
    int right = 0;
    int bottom = 0;
    for (int y = 0; y < image.getHeight(); y++) {
      for (int x = 0; x < image.getWidth(); x++) {
        if (image.getRGB(x, y) >>> 24 != 0) {
          right = Math.max(right, x + 1);
          bottom = Math.max(bottom, y + 1);
        }
      }
    }
    assertEquals(GunsmithLayout.WIDTH, right);
    assertEquals(GunsmithLayout.HEIGHT, bottom);
  }
}
