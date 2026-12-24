package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class PocketSoundEvents {

  public static final SoundEvent REACH = event("player.pickpocket.reach");
  public static final SoundEvent LIFT = event("player.pickpocket.lift");

  public static final List<SoundEvent> ALL = List.of(REACH, LIFT);

  private PocketSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
