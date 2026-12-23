package com.grahambartley.heistcraft.downed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipHand;
import com.grahambartley.shared.animation.api.ClipOption;
import com.grahambartley.shared.animation.api.ClipPlay;
import com.grahambartley.shared.guns.api.GunChannels;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class CrawlClipsTest {

  @ParameterizedTest(name = "moved {0} blocks")
  @CsvSource({"0.0, false", "0.02, false", "0.3, true"})
  @DisplayName("a downed player crawls while they move and lies still while they do not")
  void crawlsWhileMoving(final double moved, final boolean crawls) {
    final Vec3d before = new Vec3d(10.0, 64.0, -5.0);
    final Clip expected = crawls ? CrawlClips.CRAWL : CrawlClips.LIE;
    assertEquals(expected, CrawlClips.clipFor(before, before.add(moved, 0.0, 0.0)));
  }

  @Test
  @DisplayName("lying still leaves the hand where it is in first person, and crawling moves it")
  void onlyCrawlingMovesTheHand() {
    assertTrue(CrawlClips.playOf(CrawlClips.LIE).has(ClipOption.KEEPS_HANDS_STILL));
    assertFalse(CrawlClips.playOf(CrawlClips.CRAWL).has(ClipOption.KEEPS_HANDS_STILL));
  }

  @Test
  @DisplayName(
      "the arm with the gun points where the player looks, over the crawl and a held gun's moves")
  void gunArmFollowsTheLook() {
    final ClipPlay aiming = CrawlClips.aiming();
    assertTrue(aiming.has(ClipOption.FOLLOWS_LOOK));
    assertEquals(ClipHand.ONLY_MAIN, aiming.hand());
    assertTrue(aiming.channel().priority() > ClipChannel.POSE.priority());
    assertTrue(aiming.channel().priority() > GunChannels.move(Hand.MAIN_HAND).priority());
    assertTrue(aiming.channel().priority() < ClipChannel.ACTION.priority());
  }

  @Test
  @DisplayName("every clip ships in the mod's animation file")
  void clipsShip() throws IOException {
    final String path =
        "/assets/%s/animations/%s.animation.json"
            .formatted(CrawlClips.SET.getNamespace(), CrawlClips.SET.getPath());
    try (Reader reader =
        new InputStreamReader(CrawlClips.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
      final JsonObject clips =
          JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("animations");
      assertTrue(clips.has(CrawlClips.CRAWL.name()));
      assertTrue(clips.has(CrawlClips.LIE.name()));
      assertTrue(clips.has(CrawlClips.AIM.name()));
    }
  }
}
