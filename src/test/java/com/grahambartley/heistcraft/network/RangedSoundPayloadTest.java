package com.grahambartley.heistcraft.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.sound.SoundCue;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RangedSoundPayloadTest {

  private static final Identifier KNOCK = Identifier.of("heistcraft", "block.door.knock.metal");
  private static final Vec3d WHERE = new Vec3d(-12.5, 70.25, 300.75);

  private static RangedSoundPayload roundTrip(final RangedSoundPayload payload) {
    final PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
    RangedSoundPayload.CODEC.encode(buf, payload);
    final RangedSoundPayload read = RangedSoundPayload.CODEC.decode(buf);
    assertEquals(0, buf.readableBytes());
    return read;
  }

  @ParameterizedTest
  @EnumSource(SoundCategory.class)
  @DisplayName("a client reads back exactly the sound, mixer, place, volume, pitch, and reach")
  void survivesTheWire(final SoundCategory category) {
    final RangedSoundPayload payload =
        new RangedSoundPayload(KNOCK, category, WHERE, 0.65f, 1.05f, 24);

    assertEquals(payload, roundTrip(payload));
  }

  @Test
  @DisplayName("a payload built from a cue carries everything the cue says")
  void builtFromACue() {
    final SoundCue cue =
        SoundCue.block(SoundEvent.of(KNOCK), 0.4f, 0.9f).reaching(30).in(SoundCategory.PLAYERS);

    assertEquals(
        new RangedSoundPayload(KNOCK, SoundCategory.PLAYERS, WHERE, 0.4f, 0.9f, 30),
        RangedSoundPayload.of(cue, WHERE));
  }

  @Test
  @DisplayName("a sound with no reach, name, mixer, or place is refused")
  void refusesMissingParts() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new RangedSoundPayload(KNOCK, SoundCategory.BLOCKS, WHERE, 1f, 1f, 0));
    assertThrows(
        IllegalArgumentException.class,
        () -> new RangedSoundPayload(null, SoundCategory.BLOCKS, WHERE, 1f, 1f, 16));
    assertThrows(
        IllegalArgumentException.class,
        () -> new RangedSoundPayload(KNOCK, null, WHERE, 1f, 1f, 16));
    assertThrows(
        IllegalArgumentException.class,
        () -> new RangedSoundPayload(KNOCK, SoundCategory.BLOCKS, null, 1f, 1f, 16));
  }

  @Test
  @DisplayName("the payload channel is namespaced to this mod")
  void channelIsNamespaced() {
    assertEquals("heistcraft:ranged_sound", RangedSoundPayload.ID.id().toString());
  }
}
