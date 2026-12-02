package com.grahambartley.heistcraft.item;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.item.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class BaseDoorItemTest {

  @Test
  @DisplayName("the item places the door block it was built for")
  void placesItsOwnDoorBlock() {
    final BaseDoorBlock door =
        new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());

    final BaseDoorItem item = new BaseDoorItem(door, new Item.Settings());

    assertSame(door, item.getDoorBlock());
    assertSame(door, item.getBlock());
  }
}
