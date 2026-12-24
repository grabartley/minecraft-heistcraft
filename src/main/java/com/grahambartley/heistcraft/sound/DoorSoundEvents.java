package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class DoorSoundEvents {

  public static final SoundEvent STONE_DOOR_OPEN = of("block.stone_door.open");
  public static final SoundEvent STONE_DOOR_CLOSE = of("block.stone_door.close");
  public static final SoundEvent GLASS_DOOR_OPEN = of("block.glass_door.open");
  public static final SoundEvent GLASS_DOOR_CLOSE = of("block.glass_door.close");
  public static final SoundEvent SHOJI_SLIDE = of("block.shoji_door.slide");
  public static final SoundEvent CURTAIN_DRAW = of("block.curtain_door.draw");
  public static final SoundEvent AUTOMATIC_GLIDE = of("block.automatic_door.glide");
  public static final SoundEvent VAULT_TURN = of("block.vault_door.turn");
  public static final SoundEvent VAULT_BOLT = of("block.vault_door.bolt");
  public static final SoundEvent VAULT_RUMBLE = of("block.vault_door.rumble");
  public static final SoundEvent VAULT_SEAT = of("block.vault_door.seat");
  public static final SoundEvent DRAWBRIDGE_CHAIN = of("block.drawbridge_door.chain");
  public static final SoundEvent GATE_LEVER_PULL = of("block.gate_lever.pull");
  public static final SoundEvent GATE_LEVER_LINK = of("block.gate_lever.link");
  public static final SoundEvent ALARM = of("block.door.alarm");
  public static final SoundEvent LOCKSMITH_WORK = of("entity.villager.work_locksmith");
  public static final SoundEvent VAULT_CUE_QUIET = of("vault.cue.quiet");
  public static final SoundEvent VAULT_CUE_STIRRING = of("vault.cue.stirring");
  public static final SoundEvent VAULT_CUE_ALARM = of("vault.cue.alarm");
  public static final SoundEvent VAULT_CUE_FAILSAFE = of("vault.cue.failsafe");
  public static final SoundEvent VAULT_KLAXON = of("vault.klaxon");

  public static final List<SoundEvent> ALL =
      Stream.concat(
              Stream.of(
                  STONE_DOOR_OPEN,
                  STONE_DOOR_CLOSE,
                  GLASS_DOOR_OPEN,
                  GLASS_DOOR_CLOSE,
                  SHOJI_SLIDE,
                  CURTAIN_DRAW,
                  AUTOMATIC_GLIDE,
                  VAULT_TURN,
                  VAULT_BOLT,
                  VAULT_RUMBLE,
                  VAULT_SEAT,
                  DRAWBRIDGE_CHAIN,
                  GATE_LEVER_PULL,
                  GATE_LEVER_LINK,
                  ALARM,
                  LOCKSMITH_WORK,
                  VAULT_CUE_QUIET,
                  VAULT_CUE_STIRRING,
                  VAULT_CUE_ALARM,
                  VAULT_CUE_FAILSAFE,
                  VAULT_KLAXON),
              Stream.of(
                      EnemySoundEvents.ALL,
                      KitSoundEvents.ALL,
                      ExplosiveSoundEvents.ALL,
                      StealthSoundEvents.ALL,
                      GadgetSoundEvents.ALL,
                      DownedSoundEvents.ALL,
                      PocketSoundEvents.ALL,
                      RewardSoundEvents.ALL)
                  .flatMap(List::stream))
          .toList();

  private DoorSoundEvents() {}

  private static SoundEvent of(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
