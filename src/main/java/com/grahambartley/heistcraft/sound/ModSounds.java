package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.knock.KnockMaterial;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ModSounds {

  public static final String LOCK_NAME = "block.door.lock";
  public static final String UNLOCK_NAME = "block.door.unlock";
  public static final String RATTLE_NAME = "block.door.rattle";
  public static final String PICK_NAME = "block.door.pick";
  public static final String PICK_BREAK_NAME = "block.door.pick_break";
  public static final String CHIME_NAME = "block.doorbell.chime";
  public static final String PORTCULLIS_CHAIN_NAME = "block.portcullis.chain";
  public static final String PORTCULLIS_SLAM_NAME = "block.portcullis.slam";
  public static final String PORTCULLIS_CATCH_NAME = "block.portcullis.catch";
  public static final String SHUTTER_RATTLE_NAME = "block.roller_shutter.rattle";
  public static final String SHUTTER_SHUT_NAME = "block.roller_shutter.shut";
  public static final String SHUTTER_STOW_NAME = "block.roller_shutter.stow";

  public static final String SKILL_POINT_NAME = "skill_point";
  public static final String GOLEMS_TURN_NAME = "village.golems_turn";

  private static final Map<String, SoundEvent> REGISTERED = new HashMap<>();
  private static final Map<KnockMaterial, SoundEvent> KNOCKS = new EnumMap<>(KnockMaterial.class);

  private ModSounds() {}

  public static synchronized void register() {
    if (!REGISTERED.isEmpty()) {
      return;
    }
    for (final String name :
        new String[] {
          LOCK_NAME,
          UNLOCK_NAME,
          RATTLE_NAME,
          PICK_NAME,
          PICK_BREAK_NAME,
          CHIME_NAME,
          PORTCULLIS_CHAIN_NAME,
          PORTCULLIS_SLAM_NAME,
          PORTCULLIS_CATCH_NAME,
          SHUTTER_RATTLE_NAME,
          SHUTTER_SHUT_NAME,
          SHUTTER_STOW_NAME,
          SKILL_POINT_NAME,
          GOLEMS_TURN_NAME
        }) {
      REGISTERED.put(name, registered(name));
    }
    DoorSoundEvents.ALL.forEach(
        event -> Registry.register(Registries.SOUND_EVENT, event.getId(), event));
    for (final KnockMaterial material : KnockMaterial.values()) {
      KNOCKS.put(material, registered(material.soundName()));
    }
  }

  public static SoundEvent lock() {
    return named(LOCK_NAME);
  }

  public static SoundEvent unlock() {
    return named(UNLOCK_NAME);
  }

  public static SoundEvent rattle() {
    return named(RATTLE_NAME);
  }

  public static SoundEvent pick() {
    return named(PICK_NAME);
  }

  public static SoundEvent pickBreak() {
    return named(PICK_BREAK_NAME);
  }

  public static SoundEvent chime() {
    return named(CHIME_NAME);
  }

  public static SoundEvent portcullisChain() {
    return named(PORTCULLIS_CHAIN_NAME);
  }

  public static SoundEvent portcullisSlam() {
    return named(PORTCULLIS_SLAM_NAME);
  }

  public static SoundEvent portcullisCatch() {
    return named(PORTCULLIS_CATCH_NAME);
  }

  public static SoundEvent shutterRattle() {
    return named(SHUTTER_RATTLE_NAME);
  }

  public static SoundEvent shutterShut() {
    return named(SHUTTER_SHUT_NAME);
  }

  public static SoundEvent shutterStow() {
    return named(SHUTTER_STOW_NAME);
  }

  public static SoundEvent skillPoint() {
    return named(SKILL_POINT_NAME);
  }

  public static SoundEvent golemsTurn() {
    return named(GOLEMS_TURN_NAME);
  }

  public static SoundEvent knock(final KnockMaterial material) {
    return require(KNOCKS.get(material), material.soundName());
  }

  private static SoundEvent named(final String name) {
    return require(REGISTERED.get(name), name);
  }

  private static SoundEvent registered(final String name) {
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, name);
    return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
  }

  private static SoundEvent require(final SoundEvent event, final String name) {
    if (event == null) {
      throw new IllegalStateException("The " + name + " sound is not registered yet");
    }
    return event;
  }
}
