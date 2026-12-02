package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class VaultCues {

  private static final int KLAXON_REACH = 48;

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
    SoundPlayer.shared().toPlayer(player, SoundCue.block(musicFor(band), 1.0f, 1.0f));
  }

  public static void klaxon(final ServerWorld world, final VaultSite site) {
    final SoundCue cue =
        SoundCue.block(DoorSoundEvents.VAULT_KLAXON, 1.0f, 1.0f).reaching(KLAXON_REACH);
    final List<BlockPos> lamps = site.fixtures(VaultFixture.LAMP).stream().toList();
    for (final ServerPlayerEntity player : world.getPlayers()) {
      final Optional<BlockPos> lamp = VaultLamps.nearest(lamps, player.getBlockPos());
      final boolean inside = site.contains(player.getBlockPos());
      if (lamp.isPresent()
          && (inside || lamp.get().isWithinDistance(player.getPos(), KLAXON_REACH))) {
        SoundPlayer.shared().toPlayerFrom(player, Vec3d.ofCenter(lamp.get()), cue);
      } else if (inside) {
        SoundPlayer.shared().toPlayer(player, cue);
      }
    }
  }
}
