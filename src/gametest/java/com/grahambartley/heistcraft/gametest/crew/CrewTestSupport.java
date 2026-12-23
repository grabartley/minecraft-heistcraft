package com.grahambartley.heistcraft.gametest.crew;

import com.grahambartley.heistcraft.crew.Crews;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class CrewTestSupport {

  private CrewTestSupport() {}

  public static void crewOf(final ServerPlayerEntity leader, final ServerPlayerEntity... members) {
    final Crews crews = Crews.of(leader.getServer());
    crews.change(roster -> roster.create(leader.getUuid()));
    for (final ServerPlayerEntity member : members) {
      crews.change(roster -> roster.invite(leader.getUuid(), member.getUuid(), members.length + 1));
      crews.change(roster -> roster.join(member.getUuid(), leader.getUuid(), members.length + 1));
    }
  }

  public static void join(final ServerPlayerEntity leader, final ServerPlayerEntity member) {
    final Crews crews = Crews.of(leader.getServer());
    crews.change(roster -> roster.invite(leader.getUuid(), member.getUuid(), Integer.MAX_VALUE));
    crews.change(roster -> roster.join(member.getUuid(), leader.getUuid(), Integer.MAX_VALUE));
  }

  public static void disband(final MinecraftServer server, final ServerPlayerEntity... players) {
    for (final ServerPlayerEntity player : players) {
      Crews.of(server).change(roster -> roster.leave(player.getUuid()));
    }
  }
}
