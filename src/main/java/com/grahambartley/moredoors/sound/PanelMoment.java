package com.grahambartley.moredoors.sound;

public enum PanelMoment {
  TRAVEL,
  SHUT,
  STOWED;

  public boolean heardFromTheTop() {
    return this != SHUT;
  }
}
