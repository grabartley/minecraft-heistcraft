package com.grahambartley.heistcraft.tools.structures.world;

import com.grahambartley.heistcraft.tools.structures.template.BlockState;

@FunctionalInterface
public interface ShellBlock {

  String at(int x, int y, int z);

  static ShellBlock of(final String block) {
    final String state = BlockState.of(block);
    return (x, y, z) -> state;
  }
}
