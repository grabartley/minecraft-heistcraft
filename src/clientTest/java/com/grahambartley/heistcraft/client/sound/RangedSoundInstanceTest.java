package com.grahambartley.heistcraft.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RangedSoundInstanceTest {

  private static final Vec3d DOOR_CENTRE = new Vec3d(10.5, 64.5, 10.5);
  private static final RangedSoundPayload KNOCK =
      new RangedSoundPayload(
          Identifier.of("heistcraft", "block.door.knock.wood"),
          SoundCategory.BLOCKS,
          DOOR_CENTRE,
          0.8f,
          1.1f,
          16);

  private static RangedSoundInstance resolved(final Supplier<Vec3d> listener) {
    final RangedSoundInstance sound = new RangedSoundInstance(KNOCK, listener);
    sound.getSoundSet(mock(SoundManager.class));
    return sound;
  }

  @Test
  @DisplayName("a listener at the door hears the sound at the volume the server chose")
  void fullVolumeAtTheSource() {
    final RangedSoundInstance sound = resolved(() -> DOOR_CENTRE);

    assertEquals(0.8f, sound.getVolume(), 1.0e-6f);
  }

  @Test
  @DisplayName("the volume follows the listener as they move, fading out at the radius")
  void volumeFollowsTheListener() {
    final AtomicReference<Vec3d> listener = new AtomicReference<>(DOOR_CENTRE.add(8, 0, 0));
    final RangedSoundInstance sound = resolved(listener::get);

    assertEquals(0.4f, sound.getVolume(), 1.0e-6f);

    listener.set(DOOR_CENTRE.add(0, 0, 16));
    sound.tick();

    assertEquals(0.0f, sound.getVolume(), 1.0e-6f);
  }

  @Test
  @DisplayName("distance is handled here, so the engine's own falloff is switched off")
  void theEngineDoesNotAttenuateAgain() {
    final RangedSoundInstance sound = new RangedSoundInstance(KNOCK, () -> DOOR_CENTRE);

    assertEquals(SoundInstance.AttenuationType.NONE, sound.getAttenuationType());
    assertFalse(sound.isRelative());
    assertFalse(sound.isRepeatable());
  }

  @Test
  @DisplayName("the sound plays where and in the mixer the server said")
  void placedAtTheBlockCentre() {
    final RangedSoundInstance sound = new RangedSoundInstance(KNOCK, () -> DOOR_CENTRE);

    assertEquals(DOOR_CENTRE.x, sound.getX());
    assertEquals(DOOR_CENTRE.y, sound.getY());
    assertEquals(DOOR_CENTRE.z, sound.getZ());
    assertEquals(SoundCategory.BLOCKS, sound.getCategory());
    assertEquals(KNOCK.sound(), sound.getId());
  }

  @Test
  @DisplayName("a listener who walks into range mid-sound still hears it start")
  void startsEvenWhenSilentAtFirst() {
    final RangedSoundInstance sound =
        new RangedSoundInstance(KNOCK, () -> DOOR_CENTRE.add(100, 0, 0));

    assertTrue(sound.shouldAlwaysPlay());
  }
}
