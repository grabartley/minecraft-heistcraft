package com.grahambartley.heistcraft.vault.enemy;

import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.server.network.ServerPlayerEntity;

@FunctionalInterface
public interface StolenGoods {

  AtomicReference<StolenGoods> INSTALLED = new AtomicReference<>(player -> 0);

  int carriedBy(ServerPlayerEntity player);

  static void install(final StolenGoods goods) {
    INSTALLED.set(goods);
  }

  static StolenGoods installed() {
    return INSTALLED.get();
  }
}
