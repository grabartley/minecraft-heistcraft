package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockIdentityTest {

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  @Test
  @DisplayName("a stamped lock reads back its id")
  void aStampedStackReadsBackItsId() {
    assertEquals(
        Optional.of(LockStacks.FIRST),
        LockIdentity.of(LockStacks.lock(LockMetal.IRON, LockStacks.FIRST)));
  }

  @Test
  @DisplayName("a blank lock, another item and an empty stack carry no id")
  void anythingUnstampedCarriesNoId() {
    assertTrue(LockIdentity.of(LockStacks.lock(LockMetal.IRON)).isEmpty());
    assertTrue(LockIdentity.of(new ItemStack(Items.STICK)).isEmpty());
    assertTrue(LockIdentity.of(ItemStack.EMPTY).isEmpty());
  }

  @Test
  @DisplayName("a key matches the lock it shares an id with, whatever metal it is")
  void aKeyMatchesOnlyItsOwnLock() {
    assertTrue(
        LockIdentity.matches(LockStacks.key(LockMetal.GOLD, LockStacks.FIRST), LockStacks.FIRST));
    assertFalse(
        LockIdentity.matches(
            LockStacks.key(LockMetal.NETHERITE, LockStacks.SECOND), LockStacks.FIRST));
  }
}
