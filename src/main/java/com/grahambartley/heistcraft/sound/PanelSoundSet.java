package com.grahambartley.heistcraft.sound;

import net.minecraft.sound.SoundEvent;

public record PanelSoundSet(
    SoundEvent travel, int travelEveryTicks, SoundEvent shut, SoundEvent stowed) {

  public PanelSoundSet {
    if (travel == null || shut == null || stowed == null) {
      throw new IllegalArgumentException(
          "A moving panel needs a sound for each part of its travel");
    }
    if (travelEveryTicks < 1) {
      throw new IllegalArgumentException("A travel sound repeats at most once a tick");
    }
  }

  public SoundEvent soundOf(final PanelMoment sound) {
    return switch (sound) {
      case TRAVEL -> travel;
      case SHUT -> shut;
      case STOWED -> stowed;
    };
  }
}
