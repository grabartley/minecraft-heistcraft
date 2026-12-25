package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class DownedSoundEvents {

  public static final SoundEvent DOWNED = event("player.downed");
  public static final SoundEvent REVIVED = event("player.revived");
  public static final SoundEvent LAST_STAND = event("player.last_stand");

  public static final List<SoundEvent> ALL = List.of(DOWNED, REVIVED, LAST_STAND);

  private DownedSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
