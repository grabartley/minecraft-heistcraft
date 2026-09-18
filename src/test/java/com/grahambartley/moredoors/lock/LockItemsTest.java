package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.MoreDoors;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockItemsTest {

  private RecordingLockRegistrations registrations;

  @BeforeEach
  void registerAfresh() {
    registrations = new RecordingLockRegistrations();
    LockItems.register(registrations);
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("every metal registers a lock and a key under its own name")
  void registersALockAndKeyPerMetal(final LockMetal metal) {
    final Map<Identifier, Item> registered = registrations.items();

    assertSame(
        LockItems.lock(metal), registered.get(Identifier.of(MoreDoors.MOD_ID, metal.lockName())));
    assertSame(
        LockItems.key(metal), registered.get(Identifier.of(MoreDoors.MOD_ID, metal.keyName())));
  }

  @Test
  @DisplayName("the keyring is registered once")
  void registersTheKeyring() {
    assertSame(
        LockItems.keyring(),
        registrations.items().get(Identifier.of(MoreDoors.MOD_ID, LockItems.KEYRING_NAME)));
  }

  @Test
  @DisplayName("registration covers a lock and key per metal plus the keyring, and nothing else")
  void registersExactlyTheLockSystem() {
    assertEquals(LockMetal.values().length * 2 + 1, registrations.items().size());
    assertEquals(registrations.items().size(), LockItems.all().size());
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a lock carries its own metal and a key carries its own metal")
  void carriesItsMetal(final LockMetal metal) {
    assertEquals(metal, LockItems.lock(metal).metal());
    assertEquals(metal, LockItems.key(metal).metal());
  }

  @Test
  @DisplayName("a lock never stacks, so two locks never share an identity")
  void keepsLocksUnstackable() {
    assertEquals(LockItems.LOCK_STACK_SIZE, LockItems.lock(LockMetal.IRON).getMaxCount());
    assertEquals(LockItems.KEYRING_STACK_SIZE, LockItems.keyring().getMaxCount());
  }

  @Test
  @DisplayName("the catalogue lists the locks softest first, then the keys, then the keyring")
  void listsTheCatalogueInOrder() {
    assertEquals(LockMetal.values().length, LockItems.keys().size());
    assertEquals(LockMetal.values().length, LockItems.locks().size());
    assertInstanceOf(KeyringItem.class, LockItems.all().get(LockItems.all().size() - 1));
    assertTrue(LockItems.all().containsAll(LockItems.keys()));
  }

  @Test
  @DisplayName("a catalogue needs somewhere to register its items")
  void refusesToRegisterNowhere() {
    assertThrows(IllegalArgumentException.class, () -> LockItems.register(null));
  }
}
