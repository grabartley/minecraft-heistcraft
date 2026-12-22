package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockMintingTest {

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  @Test
  @DisplayName("a blank lock is stamped with the fresh id")
  void aBlankLockGetsAFreshId() {
    final ItemStack lock = LockStacks.lock(LockMetal.GOLD);

    assertEquals(LockStacks.FIRST, LockMinting.mint(lock, () -> LockStacks.FIRST));
    assertEquals(Optional.of(LockStacks.FIRST), LockIdentity.of(lock));
  }

  @Test
  @DisplayName("two locks minted in a row get different ids")
  void everyMintedLockGetsItsOwnId() {
    assertNotEquals(
        LockMinting.mint(LockStacks.lock(LockMetal.GOLD)),
        LockMinting.mint(LockStacks.lock(LockMetal.GOLD)));
  }

  @Test
  @DisplayName("a lock that already has an id keeps it")
  void aKeyedLockKeepsItsId() {
    final ItemStack lock = LockStacks.lock(LockMetal.IRON, LockStacks.FIRST);

    assertEquals(LockStacks.FIRST, LockMinting.mint(lock, () -> LockStacks.SECOND));
    assertEquals(Optional.of(LockStacks.FIRST), LockIdentity.of(lock));
  }
}
