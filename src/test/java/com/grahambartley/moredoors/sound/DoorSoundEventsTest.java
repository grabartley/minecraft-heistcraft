package com.grahambartley.moredoors.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MoreDoors;
import java.util.Set;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorSoundEventsTest {

  @Test
  @DisplayName("every door sound belongs to this mod and appears once")
  void everySoundIsOursAndUnique() {
    assertEquals(DoorSoundEvents.ALL.size(), Set.copyOf(DoorSoundEvents.ALL).size());
    for (final SoundEvent event : DoorSoundEvents.ALL) {
      assertEquals(MoreDoors.MOD_ID, event.getId().getNamespace());
    }
  }
}
