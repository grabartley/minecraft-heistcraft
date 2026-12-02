package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockFittingTest {

  private static LockFitting fittingOf(final Block block) {
    return LockFitting.of(block.getDefaultState(), HeistCraftConfig.DEFAULT);
  }

  @Test
  @DisplayName("an ordinary door or trapdoor takes a lock")
  void ordinaryDoorsTakeALock() {
    assertEquals(
        LockFitting.TAKES_A_LOCK,
        fittingOf(new DoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())));
    assertEquals(
        LockFitting.TAKES_A_LOCK,
        fittingOf(new TrapdoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())));
  }

  @Test
  @DisplayName("a portcullis is worked by a lever, not a lock")
  void aPortcullisIsWorkedByALever() {
    assertEquals(
        LockFitting.WORKED_BY_A_LEVER,
        fittingOf(new PortcullisDoorBlock(BlockSetType.IRON, AbstractBlock.Settings.create())));
  }

  @Test
  @DisplayName("a saloon door cannot take a lock")
  void aSaloonDoorIsNotLockable() {
    assertEquals(
        LockFitting.NOT_LOCKABLE,
        fittingOf(new SaloonDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())));
  }
}
