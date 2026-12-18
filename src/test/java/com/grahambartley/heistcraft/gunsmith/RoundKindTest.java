package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoundKindTest {

  @Test
  @DisplayName("each kind of round has its own item tag in the heistcraft namespace")
  void tags() {
    assertEquals("heistcraft:pistol_rounds", RoundKind.PISTOL.tag().id().toString());
    assertEquals("heistcraft:rifle_rounds", RoundKind.RIFLE.tag().id().toString());
    assertEquals("heistcraft:shotgun_shells", RoundKind.SHELL.tag().id().toString());
  }
}
