package com.grahambartley.heistcraft.sound;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class RewardSoundEvents {

  public static final SoundEvent GHOST_GOT_AWAY = event("reward.ghost.got_away");
  public static final SoundEvent GHOST_CLEANED_OUT = event("reward.ghost.cleaned_out");
  public static final SoundEvent GHOST_NOT_A_SCRATCH = event("reward.ghost.not_a_scratch");
  public static final SoundEvent GHOST_THE_PERFECT_JOB = event("reward.ghost.the_perfect_job");
  public static final SoundEvent CON_GOT_AWAY = event("reward.con.got_away");
  public static final SoundEvent CON_CLEANED_OUT = event("reward.con.cleaned_out");
  public static final SoundEvent CON_NOT_A_SCRATCH = event("reward.con.not_a_scratch");
  public static final SoundEvent CON_THE_PERFECT_JOB = event("reward.con.the_perfect_job");
  public static final SoundEvent LOUD_GOT_AWAY = event("reward.loud.got_away");
  public static final SoundEvent LOUD_CLEANED_OUT = event("reward.loud.cleaned_out");
  public static final SoundEvent LOUD_NOT_A_SCRATCH = event("reward.loud.not_a_scratch");
  public static final SoundEvent LOUD_THE_PERFECT_JOB = event("reward.loud.the_perfect_job");
  public static final SoundEvent COIN_COUNT = event("reward.coin_count");
  public static final SoundEvent COIN_TOTAL = event("reward.coin_total");
  public static final SoundEvent FIRST_FIND = event("reward.first_find");
  public static final SoundEvent PRIZE_CHEST_HUM = event("block.prize_chest.hum");
  public static final SoundEvent PRIZE_CHEST_CHIME = event("block.prize_chest.chime");
  public static final SoundEvent PRIZE_CHEST_OPEN = event("block.prize_chest.open");
  public static final SoundEvent PRIZE_CHEST_OPEN_UNIQUE = event("block.prize_chest.open_unique");
  public static final SoundEvent VAULT_DOOR_BOOM = event("block.vault_door.boom");

  public static final List<SoundEvent> ALL =
      List.of(
          GHOST_GOT_AWAY,
          GHOST_CLEANED_OUT,
          GHOST_NOT_A_SCRATCH,
          GHOST_THE_PERFECT_JOB,
          CON_GOT_AWAY,
          CON_CLEANED_OUT,
          CON_NOT_A_SCRATCH,
          CON_THE_PERFECT_JOB,
          LOUD_GOT_AWAY,
          LOUD_CLEANED_OUT,
          LOUD_NOT_A_SCRATCH,
          LOUD_THE_PERFECT_JOB,
          COIN_COUNT,
          COIN_TOTAL,
          FIRST_FIND,
          PRIZE_CHEST_HUM,
          PRIZE_CHEST_CHIME,
          PRIZE_CHEST_OPEN,
          PRIZE_CHEST_OPEN_UNIQUE,
          VAULT_DOOR_BOOM);

  private RewardSoundEvents() {}

  private static SoundEvent event(final String name) {
    return SoundEvent.of(Identifier.of(HeistCraft.MOD_ID, name));
  }
}
