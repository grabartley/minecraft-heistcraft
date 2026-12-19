package com.grahambartley.heistcraft.sound;

import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public record SoundCue(
    SoundEvent sound, SoundCategory category, float volume, float pitch, int radius) {

  public static final int DEFAULT_RADIUS = 16;

  public SoundCue {
    if (sound == null || category == null) {
      throw new IllegalArgumentException("A sound cue needs a sound and a mixer category");
    }
    if (radius < 1) {
      throw new IllegalArgumentException("A sound cue must reach at least one block");
    }
  }

  public static SoundCue block(final SoundEvent sound, final float volume, final float pitch) {
    return new SoundCue(sound, SoundCategory.BLOCKS, volume, pitch, DEFAULT_RADIUS);
  }

  public static SoundCue player(final SoundEvent sound, final float volume, final float pitch) {
    return new SoundCue(sound, SoundCategory.PLAYERS, volume, pitch, DEFAULT_RADIUS);
  }

  public SoundCue reaching(final int blocks) {
    return new SoundCue(sound, category, volume, pitch, blocks);
  }

  public SoundCue in(final SoundCategory mixer) {
    return new SoundCue(sound, mixer, volume, pitch, radius);
  }
}
