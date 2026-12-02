package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockVisibilityTest {

  private static boolean drawnOn(final Block block, final HeistCraftConfig config) {
    return LockVisibility.isDrawn(block.getDefaultState(), config);
  }

  @Test
  @DisplayName("a lock kept on a portcullis is drawn, though a portcullis takes no new lock")
  void aKeptLockShowsOnAPortcullis() {
    assertTrue(
        drawnOn(
            new PortcullisDoorBlock(BlockSetType.IRON, AbstractBlock.Settings.create()),
            HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("nothing is drawn on a saloon door, which never carries a lock")
  void aSaloonDoorDrawsNoLock() {
    assertFalse(
        drawnOn(
            new SaloonDoorBlock(
                BlockSetType.OAK,
                AbstractBlock.Settings.create(),
                DoorInteractionPipeline.STANDARD),
            HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("nothing is drawn on a block that holds no attachment")
  void aPlainBlockDrawsNoLock() {
    assertFalse(drawnOn(new Block(AbstractBlock.Settings.create()), HeistCraftConfig.DEFAULT));
  }

  @ParameterizedTest(name = "locks on {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a door's lock shows only while locks are on")
  void aDoorFollowsTheLocksSetting(final boolean enabled) {
    assertEquals(
        enabled,
        drawnOn(
            new DoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create()),
            HeistCraftConfig.DEFAULT.withLocks(LockConfig.DEFAULT.withLocksEnabled(enabled))));
  }

  @Test
  @DisplayName("a sleeping trapdoor lock is not drawn")
  void aSleepingTrapdoorLockIsHidden() {
    assertFalse(
        drawnOn(
            new TrapdoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create()),
            HeistCraftConfig.DEFAULT.withHatches(
                HatchConfig.DEFAULT.withTrapdoorLocksEnabled(false))));
  }
}
