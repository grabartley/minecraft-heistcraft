package com.grahambartley.heistcraft.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Set;
import net.minecraft.sound.SoundEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GadgetSoundEventsTest {

  @Test
  @DisplayName("every gadget sound is ours, appears once and is registered with the rest")
  void oursUniqueAndRegistered() {
    assertEquals(GadgetSoundEvents.ALL.size(), Set.copyOf(GadgetSoundEvents.ALL).size());
    for (final SoundEvent event : GadgetSoundEvents.ALL) {
      assertEquals(HeistCraft.MOD_ID, event.getId().getNamespace());
      assertTrue(DoorSoundEvents.ALL.contains(event), event.getId().toString());
    }
  }
}
