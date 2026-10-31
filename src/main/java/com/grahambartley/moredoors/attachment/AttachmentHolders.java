package com.grahambartley.moredoors.attachment;

import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;

public final class AttachmentHolders {

  private AttachmentHolders() {}

  public static boolean holds(final Block block) {
    return block instanceof DoorBlock || block instanceof TrapdoorBlock;
  }
}
