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
import net.minecraft.network.packet.s2c.common.SynchronizeTagsS2CPacket;
import net.minecraft.network.packet.s2c.play.SynchronizeRecipesS2CPacket;
import net.minecraft.registry.tag.TagPacketSerializer;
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
    final SynchronizeTagsS2CPacket tags =
        new SynchronizeTagsS2CPacket(
            TagPacketSerializer.serializeTags(server.getCombinedDynamicRegistries()));
    final SynchronizeRecipesS2CPacket recipes =
        new SynchronizeRecipesS2CPacket(server.getRecipeManager().sortedValues());
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      if (player.currentScreenHandler instanceof GunsmithScreenHandler) {
        player.closeHandledScreen();
      }
      player.networkHandler.sendPacket(tags);
      player.networkHandler.sendPacket(recipes);
      player.getRecipeBook().sendInitRecipesPacket(player);
    }
  }
}
