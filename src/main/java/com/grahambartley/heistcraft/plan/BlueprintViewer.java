package com.grahambartley.heistcraft.plan;

import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.util.Hand;

@FunctionalInterface
public interface BlueprintViewer {

  AtomicReference<BlueprintViewer> INSTALLED = new AtomicReference<>(hand -> {});

  void open(Hand hand);

  static void install(final BlueprintViewer viewer) {
    INSTALLED.set(viewer);
  }

  static BlueprintViewer installed() {
    return INSTALLED.get();
  }
}
