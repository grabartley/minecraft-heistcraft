package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MatchingKeyTest {

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a lock's key shares its id and its metal")
  void theKeySharesTheLocksIdAndMetal(final LockMetal metal) {
    final ItemStack key = MatchingKey.forLock(LockStacks.lock(metal, LockStacks.FIRST));

    assertSame(LockItems.key(metal), key.getItem());
    assertTrue(LockIdentity.matches(key, LockStacks.FIRST));
  }

  @Test
  @DisplayName("a blank lock and an item that is no lock give no key")
  void onlyAKeyedLockGivesAKey() {
    assertTrue(MatchingKey.forLock(LockStacks.lock(LockMetal.IRON)).isEmpty());
    assertTrue(MatchingKey.forLock(new ItemStack(Items.STICK)).isEmpty());
  }
}
