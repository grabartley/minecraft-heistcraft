package com.grahambartley.heistcraft.awareness;

import java.util.function.Predicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class GolemGrudges {

  private static Predicate<ServerPlayerEntity> grudge = player -> false;

  private GolemGrudges() {}

  public static void install(final Predicate<ServerPlayerEntity> held) {
    grudge = held;
  }

  public static boolean against(final ServerPlayerEntity player) {
    return grudge.test(player);
  }
}
