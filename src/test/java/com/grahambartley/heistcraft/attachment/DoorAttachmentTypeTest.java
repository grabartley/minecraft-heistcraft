package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.mojang.serialization.Codec;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DoorAttachmentTypeTest {

  @Test
  @DisplayName("the saved data id is namespaced to the mod so it cannot collide with another mod")
  void savedDataIdIsNamespaced() {
    assertEquals("heistcraft_locks", new DoorAttachmentType<>("locks", Codec.STRING).savedDataId());
  }

  @ParameterizedTest
  @ValueSource(strings = {"locks", "sliding_state", "a1"})
  @DisplayName("ids that are safe as a save file name are accepted")
  void validIds(final String id) {
    assertEquals(id, new DoorAttachmentType<>(id, Codec.STRING).id());
  }

  @ParameterizedTest
  @ValueSource(strings = {"", " ", "Locks", "lock-s", "lock.s", "lock/s", "lock s"})
  @DisplayName("an id that would be unsafe or ambiguous as a save file name is rejected")
  void invalidIds(final String id) {
    assertThrows(IllegalArgumentException.class, () -> new DoorAttachmentType<>(id, Codec.STRING));
  }

  @Test
  @DisplayName("a type cannot be built without an id or a codec")
  void nullsRejected() {
    assertThrows(NullPointerException.class, () -> new DoorAttachmentType<>(null, Codec.STRING));
    assertThrows(NullPointerException.class, () -> new DoorAttachmentType<>("locks", null));
  }
}
