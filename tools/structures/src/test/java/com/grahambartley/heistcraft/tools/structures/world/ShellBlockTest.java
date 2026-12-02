package com.grahambartley.heistcraft.tools.structures.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ShellBlockTest {

  @Test
  void aNamedShellIsTheSameBlockEverywhere() {
    final ShellBlock shell = ShellBlock.of("deepslate_bricks");
    assertEquals("minecraft:deepslate_bricks", shell.at(0, 0, 0));
    assertEquals("minecraft:deepslate_bricks", shell.at(9, 4, 2));
  }
}
