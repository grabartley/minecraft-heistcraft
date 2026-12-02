package com.grahambartley.heistcraft.sound;

public enum PanelMoment {
  TRAVEL,
  SHUT,
  STOWED;

  public boolean heardFromTheTop() {
    return this != SHUT;
  }
}
