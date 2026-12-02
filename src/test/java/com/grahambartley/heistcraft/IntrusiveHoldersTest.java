package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class IntrusiveHoldersTest {

  @Test
  @DisplayName("a block and an item built after the snapshot are let go once it is released")
  void releasesWhatWasBuiltSinceTheSnapshot() {
    final int before = IntrusiveHolders.count();
    final IntrusiveHolders snapshot = IntrusiveHolders.snapshot();
    new Block(AbstractBlock.Settings.create());
    new Item(new Item.Settings());

    assertEquals(before + 2, IntrusiveHolders.count());
    snapshot.releaseAddedSince();

    assertEquals(before, IntrusiveHolders.count());
  }

  @Test
  @DisplayName("a block built before the snapshot keeps its holder, so earlier work stays usable")
  void keepsWhatWasBuiltBeforeTheSnapshot() {
    final Block earlier = new Block(AbstractBlock.Settings.create());
    final int before = IntrusiveHolders.count();

    IntrusiveHolders.snapshot().releaseAddedSince();

    assertEquals(before, IntrusiveHolders.count());
    assertSame(earlier, earlier.getRegistryEntry().value());
  }
}
