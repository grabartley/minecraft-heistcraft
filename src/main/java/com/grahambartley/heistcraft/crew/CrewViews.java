package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CrewViews {

  private CrewViews() {}

  public static List<CrewMate> matesOf(
      final MinecraftServer server, final Crew crew, final ServerPlayerEntity viewer) {
    final Optional<DimensionKey> viewerSite = VaultOccupants.siteOf(viewer);
    return crew.members().stream()
        .filter(member -> !member.equals(viewer.getUuid()))
        .map(member -> mate(server, member, viewerSite))
        .toList();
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
        online != null
            && viewerSite.isPresent()
            && VaultOccupants.siteOf(online).equals(viewerSite);
    return new CrewMate(
        member,
        nameOf(server, member),
        CrewState.of(
            online != null,
            online != null && online.isAlive(),
            shares,
            online != null && Downed.isDown(online)));
  }
}
