package com.grahambartley.heistcraft.gate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GateLeverLinksTest {

  private static final BlockPos GATE = new BlockPos(1, 64, 2);
  private static final BlockPos OTHER_GATE = new BlockPos(9, 64, 2);
  private static final BlockPos NEAR = new BlockPos(3, 64, 2);
  private static final BlockPos FAR = new BlockPos(1, 64, 9);

  @Test
  @DisplayName("one gate can have many levers")
  void oneGateManyLevers() {
    final GateLeverLinks links = new GateLeverLinks();
    links.link(GATE, NEAR);
    links.link(GATE, FAR);
    links.link(OTHER_GATE, new BlockPos(0, 0, 0));

    assertEquals(Set.of(NEAR, FAR), links.leversOf(GATE));
  }

  @Test
  @DisplayName("a broken lever stops being followed")
  void unlinking() {
    final GateLeverLinks links = new GateLeverLinks();
    links.link(GATE, NEAR);
    links.unlink(GATE, NEAR);

    assertEquals(Set.of(), links.leversOf(GATE));
  }

  @Test
  @DisplayName("linking the same lever twice saves nothing new")
  void relinkingIsNoChange() {
    final GateLeverLinks links = new GateLeverLinks();
    links.link(GATE, NEAR);
    links.setDirty(false);

    links.link(GATE, NEAR);

    assertFalse(links.isDirty());
  }

  @Test
  @DisplayName("links survive being written out and read back")
  void survivesARestart() {
    final GateLeverLinks links = new GateLeverLinks();
    links.link(GATE, NEAR);
    links.link(GATE, FAR);
    links.link(OTHER_GATE, NEAR);
    assertTrue(links.isDirty());

    final GateLeverLinks loaded =
        GateLeverLinks.fromNbt(links.writeNbt(new NbtCompound(), null), null);

    assertEquals(Set.of(NEAR, FAR), loaded.leversOf(GATE));
    assertEquals(Set.of(NEAR), loaded.leversOf(OTHER_GATE));
    assertFalse(loaded.isDirty());
  }
}
