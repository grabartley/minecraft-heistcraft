package com.grahambartley.heistcraft.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClientSoundPlayerTest {

  private static final Identifier PICK = Identifier.of("heistcraft", "block.door.pick");

  private final List<SoundInstance> played = new ArrayList<>();
  private final ClientSoundPlayer player = new ClientSoundPlayer(played::add, () -> Vec3d.ZERO);

  @Test
  @DisplayName("a sound the server sends plays at its place, fading with the listener's distance")
  void playsServerSoundsWithRange() {
    player.playRanged(
        new RangedSoundPayload(PICK, SoundCategory.BLOCKS, new Vec3d(4, 0, 0), 1f, 1f, 16));

    assertEquals(1, played.size());
    final RangedSoundInstance sound = assertInstanceOf(RangedSoundInstance.class, played.get(0));
    assertEquals(4.0, sound.getX());
  }

  @Test
  @DisplayName("an interface sound plays for this player only, with no place in the world")
  void playsInterfaceSoundsWithoutAPlace() {
    player.playInterface(SoundEvent.of(PICK), 1.3f, 0.5f);

    assertEquals(1, played.size());
    final SoundInstance sound = played.get(0);
    assertEquals(PICK, sound.getId());
    assertTrue(sound.isRelative());
    assertEquals(SoundInstance.AttenuationType.NONE, sound.getAttenuationType());
  }
}
