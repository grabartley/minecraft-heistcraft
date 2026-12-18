package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class CrewViews {

  private CrewViews() {}

  public static List<CrewMate> matesOf(
      final MinecraftServer server, final Crew crew, final ServerPlayerEntity viewer) {
    final Optional<DimensionKey> viewerSite = structureOf(viewer);
    return crew.members().stream()
        .filter(member -> !member.equals(viewer.getUuid()))
        .map(member -> mate(server, member, viewerSite))
        .toList();
  }

  public static Optional<DimensionKey> structureOf(final ServerPlayerEntity player) {
    final ServerWorld world = player.getServerWorld();
    return VaultSites.of(world).at(player.getBlockPos()).map(site -> DimensionKey.of(world, site));
  }

  public static String nameOf(final MinecraftServer server, final UUID player) {
    final ServerPlayerEntity online = server.getPlayerManager().getPlayer(player);
    if (online != null) {
      return online.getGameProfile().getName();
    }
    return Optional.ofNullable(server.getUserCache())
        .flatMap(cache -> cache.getByUuid(player))
        .map(GameProfile::getName)
        .orElse(player.toString());
  }

  private static CrewMate mate(
      final MinecraftServer server, final UUID member, final Optional<DimensionKey> viewerSite) {
    final ServerPlayerEntity online = server.getPlayerManager().getPlayer(member);
    final boolean shares =
        online != null && viewerSite.isPresent() && structureOf(online).equals(viewerSite);
    return new CrewMate(
        member,
        nameOf(server, member),
        CrewState.of(online != null, online != null && online.isAlive(), shares));
  }
}
