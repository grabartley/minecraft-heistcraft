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
class KeyringContentsTest {

  private static final int CAPACITY = 2;

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  private static KeyringContents twoKeys() {
    return KeyringContents.EMPTY
        .with(LockStacks.key(LockMetal.IRON, LockStacks.FIRST))
        .with(LockStacks.key(LockMetal.GOLD, LockStacks.SECOND));
  }

  @Test
  @DisplayName("keys put on a ring read back from it in order")
  void keysReadBackInOrder() {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    twoKeys().applyTo(ring);

    final KeyringContents read = KeyringContents.of(ring);

    assertEquals(2, read.size());
    assertEquals(Optional.of(LockStacks.FIRST), LockIdentity.of(read.keys().get(0)));
    assertEquals(Optional.of(LockStacks.SECOND), LockIdentity.of(read.keys().get(1)));
  }

  @Test
  @DisplayName("a full ring takes no more keys")
  void aFullRingTakesNoMoreKeys() {
    assertTrue(twoKeys().isFull(CAPACITY));
    assertFalse(twoKeys().accepts(LockStacks.key(LockMetal.IRON, LockStacks.FIRST), CAPACITY));
  }

  @Test
  @DisplayName("only a key goes on a ring, not another ring, a lock or any other item")
  void onlyKeysGoOn() {
    final ItemStack ring = LockStacks.keyring(LockStacks.key(LockMetal.IRON, LockStacks.FIRST));

    assertFalse(KeyringContents.EMPTY.accepts(ring, CAPACITY));
    assertFalse(KeyringContents.EMPTY.accepts(LockStacks.lock(LockMetal.IRON), CAPACITY));
    assertFalse(KeyringContents.EMPTY.accepts(new ItemStack(Items.STICK), CAPACITY));
    assertFalse(KeyringContents.EMPTY.accepts(ItemStack.EMPTY, CAPACITY));
    assertTrue(KeyringContents.EMPTY.with(ring).isEmpty());
  }

  @Test
  @DisplayName("a stack of keys goes on one key at a time")
  void aStackGoesOnOneAtATime() {
    final KeyringContents contents =
        KeyringContents.EMPTY.with(
            LockStacks.key(LockMetal.IRON, LockStacks.FIRST).copyWithCount(8));

    assertEquals(1, contents.size());
    assertEquals(1, contents.keys().get(0).getCount());
  }

  @Test
  @DisplayName("the last key on is the first key off")
  void theLastKeyOnComesOffFirst() {
    assertEquals(Optional.of(LockStacks.SECOND), LockIdentity.of(twoKeys().last().orElseThrow()));
    assertEquals(
        Optional.of(LockStacks.FIRST), LockIdentity.of(twoKeys().withoutLast().keys().get(0)));
  }
}
