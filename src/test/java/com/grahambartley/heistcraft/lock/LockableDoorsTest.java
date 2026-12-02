package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockableDoorsTest {

  @Test
  @DisplayName("an ordinary door holds a lock")
  void anOrdinaryDoorHoldsALock() {
    assertTrue(
        LockableDoors.isLockable(
            new DoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create()).getDefaultState()));
  }

  @Test
  @DisplayName("a portcullis holds no lock")
  void aPortcullisHoldsNoLock() {
    assertFalse(
        LockableDoors.isLockable(
            new PortcullisDoorBlock(BlockSetType.IRON, AbstractBlock.Settings.create())
                .getDefaultState()));
  }

  @Test
  @DisplayName("a saloon door holds no lock, because it swings both ways and comes back to rest")
  void aSaloonDoorHoldsNoLock() {
    assertFalse(
        LockableDoors.isLockable(
            new SaloonDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())
                .getDefaultState()));
  }

  @Test
  @DisplayName("a trapdoor holds a lock")
  void aTrapdoorHoldsALock() {
    assertTrue(
        LockableDoors.isLockable(
            new TrapdoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create())
                .getDefaultState()));
  }

  @Test
  @DisplayName("a block that is not a door holds no lock")
  void somethingThatIsNotADoorHoldsNoLock() {
    assertFalse(
        LockableDoors.isLockable(new Block(AbstractBlock.Settings.create()).getDefaultState()));
  }

  @Test
  @DisplayName("no block at all holds no lock")
  void nothingHoldsNoLock() {
    assertFalse(LockableDoors.isLockable(null));
  }
}
