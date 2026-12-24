package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RewardSoundEventsTest {

  private static final Path SOUNDS = Path.of("src/main/resources/assets/heistcraft/sounds");
  private static final String PAGE = "OggS";
  private static final String IDENTIFICATION = "\u0001vorbis";
  private static final int LENGTH_AT = 6;
  private static final int CHANNELS_AT = 11;
  private static final int RATE_AT = 12;

  private record Recording(int channels, double seconds) {}

  @Test
  @DisplayName("every reward sound is ours, appears once and is registered with the rest")
  void oursUniqueAndRegistered() {
    assertEquals(RewardSoundEvents.ALL.size(), Set.copyOf(RewardSoundEvents.ALL).size());
    for (final SoundEvent event : RewardSoundEvents.ALL) {
      assertEquals(HeistCraft.MOD_ID, event.getId().getNamespace());
      assertTrue(DoorSoundEvents.ALL.contains(event), event.getId().toString());
    }
  }

  @ParameterizedTest(name = "{0} lasts {1} seconds")
  @CsvSource({"got_away, 3", "cleaned_out, 4", "not_a_scratch, 4", "the_perfect_job, 6"})
  @DisplayName("each result's tune is as long for every approach as its banner")
  void tunesMatchTheirBanners(final String result, final double seconds) throws IOException {
    for (final String approach : new String[] {"ghost", "con", "loud"}) {
      final String name = "reward/" + approach + "/" + result;
      assertEquals(new Recording(2, seconds), recording(name), name);
    }
  }

  @ParameterizedTest(name = "{0} lasts {1} seconds")
  @CsvSource({
    "hum, 4",
    "chime, 3",
    "open, 1.5",
    "open_unique, 3",
  })
  @DisplayName("the prize chest's sounds are placed in the world and last as long as its clips")
  void chestSoundsMatchTheirClips(final String name, final double seconds) throws IOException {
    assertEquals(new Recording(1, seconds), recording("block/prize_chest/" + name));
  }

  @Test
  @DisplayName(
      "the vault door boom is placed in the world, and it and the coin count take 2 seconds")
  void twoSecondMoments() throws IOException {
    assertEquals(new Recording(1, 2), recording("block/vault_door/boom"));
    assertEquals(new Recording(2, 2), recording("reward/coin_count"));
  }

  private static Recording recording(final String name) throws IOException {
    final byte[] bytes = Files.readAllBytes(SOUNDS.resolve(name + ".ogg"));
    final String text = new String(bytes, StandardCharsets.ISO_8859_1);
    final ByteBuffer ogg = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
    final int header = text.indexOf(IDENTIFICATION);
    final long samples = ogg.getLong(text.lastIndexOf(PAGE) + LENGTH_AT);
    return new Recording(
        ogg.get(header + CHANNELS_AT), (double) samples / ogg.getInt(header + RATE_AT));
  }
}
