package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrapdoorLocksTest {

  private static BlockState trapdoor() {
    return new TrapdoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create()).getDefaultState();
  }

  private static BlockState door() {
    return new DoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create()).getDefaultState();
  }

  private static HeistCraftConfig config(final boolean locks, final boolean trapdoors) {
    return HeistCraftConfig.DEFAULT
        .withLocks(LockConfig.DEFAULT.withLocksEnabled(locks))
        .withHatches(HatchConfig.DEFAULT.withTrapdoorLocksEnabled(trapdoors));
  }

  @ParameterizedTest(name = "locks {0}, trapdoor locks {1}")
  @CsvSource({"true,true,true", "true,false,false", "false,true,false", "false,false,false"})
  @DisplayName("a trapdoor's locks need both settings on")
  void aTrapdoorNeedsBothSettings(
      final boolean locks, final boolean trapdoors, final boolean enforced) {
    assertEquals(enforced, TrapdoorLocks.enforced(config(locks, trapdoors), trapdoor()));
  }

  @ParameterizedTest(name = "locks {0}, trapdoor locks {1}")
  @CsvSource({"true,true,true", "true,false,true", "false,true,false"})
  @DisplayName("a door ignores the trapdoor setting")
  void aDoorIgnoresTheTrapdoorSetting(
      final boolean locks, final boolean trapdoors, final boolean enforced) {
    assertEquals(enforced, TrapdoorLocks.enforced(config(locks, trapdoors), door()));
  }

  @Test
  @DisplayName("the rules for a door are the lock settings as they stand")
  void aDoorKeepsTheLockSettings() {
    final HeistCraftConfig config = config(true, false);

    assertSame(config.locks(), TrapdoorLocks.rulesFor(config, door()));
  }
}
