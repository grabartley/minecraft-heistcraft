package com.grahambartley.heistcraft.lock;

import java.util.UUID;
import net.minecraft.item.ItemStack;

final class LockStacks {

  static final UUID FIRST = UUID.fromString("11111111-2222-3333-4444-555555555555");
  static final UUID SECOND = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  private LockStacks() {}

  static void register() {
    LockComponents.register();
    LockItems.register(new RecordingLockRegistrations());
  }

  static ItemStack lock(final LockMetal metal) {
    return new ItemStack(LockItems.lock(metal));
  }

  static ItemStack lock(final LockMetal metal, final UUID id) {
    final ItemStack lock = lock(metal);
    LockIdentity.stamp(lock, id);
    return lock;
  }

  static ItemStack key(final LockMetal metal, final UUID id) {
    return MatchingKey.cut(metal, id);
  }

  static ItemStack keyring(final ItemStack... keys) {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    KeyringContents contents = KeyringContents.EMPTY;
    for (final ItemStack key : keys) {
      contents = contents.with(key);
    }
    contents.applyTo(ring);
    return ring;
  }
}
