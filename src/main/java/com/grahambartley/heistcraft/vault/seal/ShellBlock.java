package com.grahambartley.heistcraft.vault.seal;

import java.util.function.Supplier;
import net.minecraft.block.Block;

public final class ShellBlock extends Block {

  private final Supplier<Block> plain;

  public ShellBlock(final Settings settings, final Supplier<Block> plain) {
    super(settings);
    this.plain = plain;
  }

  public Block plain() {
    return plain.get();
  }
}
