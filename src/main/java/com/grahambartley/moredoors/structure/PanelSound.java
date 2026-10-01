package com.grahambartley.moredoors.structure;

public enum PanelSound {
  TRAVEL,
  SHUT,
  STOWED;

  public boolean heardFromTheTop() {
    return this != SHUT;
  }
}
