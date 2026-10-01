package com.grahambartley.moredoors.structure;

import net.minecraft.sound.SoundEvent;

public record PanelSounds(
    SoundEvent travel, int travelEveryTicks, SoundEvent shut, SoundEvent stowed) {

  public PanelSounds {
    if (travel == null || shut == null || stowed == null) {
      throw new IllegalArgumentException(
          "A moving panel needs a sound for each part of its travel");
    }
    if (travelEveryTicks < 1) {
      throw new IllegalArgumentException("A travel sound repeats at most once a tick");
    }
  }

  public SoundEvent soundOf(final PanelSound sound) {
    return switch (sound) {
      case TRAVEL -> travel;
      case SHUT -> shut;
      case STOWED -> stowed;
    };
  }
}
