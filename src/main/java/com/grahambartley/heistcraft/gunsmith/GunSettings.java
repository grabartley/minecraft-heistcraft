package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.WorldConfig;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import com.grahambartley.shared.config.api.WorldSettings;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.function.Supplier;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

public final class GunSettings {

  private static volatile Supplier<GunConfig> clientSettings = () -> GunConfig.DEFAULT;

  private GunSettings() {}

  public static void register() {
    GunEvents.STATS.register(
        (holder, gun, stats) -> GunDamage.ours(gun) ? worn(stats, in(holder.getWorld())) : stats);
    WorldSettings.onChange(GunConfig.GUNS_ENABLED, (server, enabled) -> showWhatCanBeMade(server));
  }

  public static void useClientSettings(final Supplier<GunConfig> settings) {
    clientSettings = settings;
  }

  public static GunConfig in(final World world) {
    return world.isClient() ? clientSettings.get() : WorldConfig.current().guns();
  }

  public static boolean canBeMade(final ItemStack made, final GunConfig guns) {
    return guns.gunsEnabled() || !Gunsmithing.isForGuns(made.getItem());
  }

  static GunStats worn(final GunStats stats, final GunConfig guns) {
    return stats
        .with(GunStat.FAILURES, guns.gunJamsEnabled() ? 1.0 : 0.0)
        .with(GunStat.CLEAN_SHOTS, guns.gunCleanShots())
        .with(GunStat.FAILURE_START, guns.gunJamStart())
        .with(GunStat.FAILURE_MAX, guns.gunJamMax());
  }

  private static void showWhatCanBeMade(final MinecraftServer server) {
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      if (player.currentScreenHandler instanceof GunsmithScreenHandler) {
        player.closeHandledScreen();
      }
    }
    server.getPlayerManager().onDataPacksReloaded();
  }
}
