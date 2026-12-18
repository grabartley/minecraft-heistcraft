package com.grahambartley.heistcraft.plan;

import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.item.ItemStack;

@FunctionalInterface
public interface BlueprintViewer {

  AtomicReference<BlueprintViewer> INSTALLED = new AtomicReference<>(stack -> {});

  void open(ItemStack blueprint);

  static void install(final BlueprintViewer viewer) {
    INSTALLED.set(viewer);
  }

  static BlueprintViewer installed() {
    return INSTALLED.get();
  }
}
