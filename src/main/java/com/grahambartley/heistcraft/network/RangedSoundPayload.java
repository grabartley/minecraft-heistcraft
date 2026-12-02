package com.grahambartley.heistcraft.network;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.sound.SoundCue;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public record RangedSoundPayload(
    Identifier sound, SoundCategory category, Vec3d pos, float volume, float pitch, int radius)
    implements CustomPayload {

  public static final CustomPayload.Id<RangedSoundPayload> ID =
      new CustomPayload.Id<>(Identifier.of(HeistCraft.MOD_ID, "ranged_sound"));

  public static final PacketCodec<PacketByteBuf, RangedSoundPayload> CODEC =
      PacketCodec.of(RangedSoundPayload::write, RangedSoundPayload::read);

  private static final SoundCategory[] CATEGORIES = SoundCategory.values();

  public RangedSoundPayload {
    if (sound == null || category == null || pos == null) {
      throw new IllegalArgumentException("A ranged sound needs a sound, a mixer, and a place");
    }
    if (radius < 1) {
      throw new IllegalArgumentException("A ranged sound must reach at least one block");
    }
  }

  public static RangedSoundPayload of(final SoundCue cue, final Vec3d pos) {
    return new RangedSoundPayload(
        cue.sound().getId(), cue.category(), pos, cue.volume(), cue.pitch(), cue.radius());
  }

  private static RangedSoundPayload read(final PacketByteBuf buf) {
    final Identifier sound = buf.readIdentifier();
    final int category = buf.readVarInt();
    if (category < 0 || category >= CATEGORIES.length) {
      throw new IllegalArgumentException("Unknown sound category " + category);
    }
    return new RangedSoundPayload(
        sound,
        CATEGORIES[category],
        new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble()),
        buf.readFloat(),
        buf.readFloat(),
        buf.readVarInt());
  }

  private void write(final PacketByteBuf buf) {
    buf.writeIdentifier(sound);
    buf.writeVarInt(category.ordinal());
    buf.writeDouble(pos.x);
    buf.writeDouble(pos.y);
    buf.writeDouble(pos.z);
    buf.writeFloat(volume);
    buf.writeFloat(pitch);
    buf.writeVarInt(radius);
  }

  @Override
  public CustomPayload.Id<? extends CustomPayload> getId() {
    return ID;
  }
}
