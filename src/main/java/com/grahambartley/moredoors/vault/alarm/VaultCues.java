package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public final class VaultCues {

  private VaultCues() {}

  public static SoundEvent musicFor(final HeatBand band) {
    return switch (band) {
      case QUIET -> DoorSoundEvents.VAULT_CUE_QUIET;
      case STIRRING -> DoorSoundEvents.VAULT_CUE_STIRRING;
      case ALARM -> DoorSoundEvents.VAULT_CUE_ALARM;
      case FAILSAFE -> DoorSoundEvents.VAULT_CUE_FAILSAFE;
    };
  }

  public static void playBand(final ServerWorld world, final VaultSite site, final HeatBand band) {
    VaultAudience.of(world, site).forEach(player -> playBand(player, band));
  }

  public static void playBand(final ServerPlayerEntity player, final HeatBand band) {
    SoundPlayer.shared()
        .toPlayer(player, SoundCue.block(musicFor(band), 1.0f, 1.0f).in(SoundCategory.MUSIC));
  }

  public static void klaxon(final ServerWorld world, final VaultSite site) {
    final SoundCue cue = SoundCue.block(DoorSoundEvents.VAULT_KLAXON, 1.0f, 1.0f);
    VaultAudience.of(world, site).forEach(player -> SoundPlayer.shared().toPlayer(player, cue));
  }
}
