package com.grahambartley.heistcraft.client.sound;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import java.util.function.Supplier;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;

public final class RangedSoundInstance extends MovingSoundInstance {

  private final Vec3d source;
  private final float loudness;
  private final int radius;
  private final Supplier<Vec3d> listener;

  public RangedSoundInstance(final RangedSoundPayload payload, final Supplier<Vec3d> listener) {
    super(SoundEvent.of(payload.sound()), payload.category(), SoundInstance.createRandom());
    this.source = payload.pos();
    this.loudness = payload.volume();
    this.radius = payload.radius();
    this.listener = listener;
    this.x = source.x;
    this.y = source.y;
    this.z = source.z;
    this.pitch = payload.pitch();
    this.attenuationType = AttenuationType.NONE;
    this.relative = false;
    this.repeat = false;
    this.volume = heard();
  }

  @Override
  public void tick() {
    volume = heard();
  }

  @Override
  public boolean shouldAlwaysPlay() {
    return true;
  }

  private float heard() {
    return loudness * SoundFalloff.gain(listener.get().distanceTo(source), radius);
  }
}
