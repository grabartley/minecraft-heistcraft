package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Set;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StealthSoundEventsTest {

  @Test
  @DisplayName("every stealth sound is ours, appears once and is registered with the rest")
  void oursUniqueAndRegistered() {
    assertEquals(StealthSoundEvents.ALL.size(), Set.copyOf(StealthSoundEvents.ALL).size());
    for (final SoundEvent event : StealthSoundEvents.ALL) {
      assertEquals(HeistCraft.MOD_ID, event.getId().getNamespace());
      assertTrue(DoorSoundEvents.ALL.contains(event), event.getId().toString());
    }
  }
}
