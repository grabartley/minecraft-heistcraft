package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.Codec;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorAttachmentRegistryTest {

  private static final DoorAttachmentType<String> LOCKS =
      new DoorAttachmentType<>("locks", Codec.STRING);
  private static final DoorAttachmentType<String> SLIDING =
      new DoorAttachmentType<>("sliding", Codec.STRING);

  private final DoorAttachmentRegistry registry = new DoorAttachmentRegistry();

  @Test
  @DisplayName("a fresh registry holds nothing, so cleanup can skip out early")
  void startsEmpty() {
    assertTrue(registry.isEmpty());
    assertEquals(0, registry.size());
    assertEquals(List.of(), registry.bindings());
  }

  @Test
  @DisplayName("registering hands the type straight back so it can be kept in one constant")
  void registerReturnsTheType() {
    assertSame(LOCKS, registry.register(LOCKS, DoorAttachmentListener.discarding()));
  }

  @Test
  @DisplayName("a registered type is bound to the listener it was registered with")
  void registerBindsTypeToListener() {
    final DoorAttachmentListener<String> listener = DoorAttachmentListener.discarding();

    registry.register(LOCKS, listener);

    final DoorAttachmentBinding<?> binding = registry.bindings().get(0);
    assertSame(LOCKS, binding.type());
    assertSame(listener, binding.listener());
  }

  @Test
  @DisplayName("types are swept in the order they were registered")
  void bindingsKeepRegistrationOrder() {
    registry.register(LOCKS, DoorAttachmentListener.discarding());
    registry.register(SLIDING, DoorAttachmentListener.discarding());

    assertEquals(2, registry.size());
    assertSame(LOCKS, registry.bindings().get(0).type());
    assertSame(SLIDING, registry.bindings().get(1).type());
  }

  @Test
  @DisplayName("two types sharing an id would share a save file, so the second is rejected")
  void duplicateIdRejected() {
    registry.register(LOCKS, DoorAttachmentListener.discarding());

    assertThrows(
        IllegalArgumentException.class,
        () ->
            registry.register(
                new DoorAttachmentType<>("locks", Codec.STRING),
                DoorAttachmentListener.discarding()));
    assertEquals(1, registry.size());
  }

  @Test
  @DisplayName("the bindings view cannot be edited from outside the registry")
  void bindingsAreUnmodifiable() {
    assertThrows(UnsupportedOperationException.class, () -> registry.bindings().clear());
  }

  @Test
  @DisplayName("the shared registry is the one instance mixins clean up against")
  void sharedIsStable() {
    assertSame(DoorAttachmentRegistry.shared(), DoorAttachmentRegistry.shared());
  }
}
