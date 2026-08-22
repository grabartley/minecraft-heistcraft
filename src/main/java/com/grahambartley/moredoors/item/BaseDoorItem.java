package com.grahambartley.moredoors.item;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import net.minecraft.item.TallBlockItem;

public class BaseDoorItem extends TallBlockItem {

  public BaseDoorItem(final BaseDoorBlock block, final Settings settings) {
    super(block, settings);
  }

  public BaseDoorBlock getDoorBlock() {
    return (BaseDoorBlock) getBlock();
  }
}
