package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Set;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DownedSoundEventsTest {

  @Test
  @DisplayName(
      "every sound of going down and getting up is ours, appears once and is registered with the rest")
  void oursUniqueAndRegistered() {
    assertEquals(DownedSoundEvents.ALL.size(), Set.copyOf(DownedSoundEvents.ALL).size());
    for (final SoundEvent event : DownedSoundEvents.ALL) {
      assertEquals(HeistCraft.MOD_ID, event.getId().getNamespace());
      assertTrue(DoorSoundEvents.ALL.contains(event), event.getId().toString());
    }
  }
}
