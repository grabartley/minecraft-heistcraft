package com.grahambartley.heistcraft.awareness;

import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class KnownFaces {

  private static Lookup lookup = Lookup.NOBODY;

  private KnownFaces() {}

  public static void install(final Lookup records) {
    lookup = records;
  }

  public static boolean recognised(final ServerPlayerEntity player) {
    return lookup.isKnown(player.getServer(), player.getUuid()) && !HeistMasks.hides(player);
  }

  public static boolean isNotorious(final MinecraftServer server, final UUID player) {
    return lookup.isNotorious(server, player);
  }

  public interface Lookup {

    Lookup NOBODY =
        new Lookup() {
          @Override
          public boolean isKnown(final MinecraftServer server, final UUID player) {
            return false;
          }

          @Override
          public boolean isNotorious(final MinecraftServer server, final UUID player) {
            return false;
          }
        };

    boolean isKnown(MinecraftServer server, UUID player);

    boolean isNotorious(MinecraftServer server, UUID player);
  }
}
