package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class LockSounds {

  public static final String LOCK_NAME = "block.door.lock";
  public static final String UNLOCK_NAME = "block.door.unlock";
  public static final String RATTLE_NAME = "block.door.rattle";

  private static volatile SoundEvent lock;
  private static volatile SoundEvent unlock;
  private static volatile SoundEvent rattle;

  private LockSounds() {}

  public static synchronized void register() {
    if (lock != null) {
      return;
    }
    lock = registered(LOCK_NAME);
    unlock = registered(UNLOCK_NAME);
    rattle = registered(RATTLE_NAME);
  }

  public static SoundEvent lock() {
    return require(lock, LOCK_NAME);
  }

  public static SoundEvent unlock() {
    return require(unlock, UNLOCK_NAME);
  }

  public static SoundEvent rattle() {
    return require(rattle, RATTLE_NAME);
  }

  private static SoundEvent registered(final String name) {
    final Identifier id = Identifier.of(MoreDoors.MOD_ID, name);
    return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
  }

  private static SoundEvent require(final SoundEvent event, final String name) {
    if (event == null) {
      throw new IllegalStateException("The " + name + " sound is not registered yet");
    }
    return event;
  }
}
