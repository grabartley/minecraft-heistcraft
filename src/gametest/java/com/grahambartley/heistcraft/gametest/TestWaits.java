package com.grahambartley.heistcraft.gametest;

import java.util.function.BooleanSupplier;
import net.minecraft.test.TestContext;

public final class TestWaits {

  private TestWaits() {}

  public static void when(
      final TestContext context,
      final int ticksLeft,
      final BooleanSupplier condition,
      final String failure,
      final Runnable then) {
    if (condition.getAsBoolean()) {
      then.run();
    } else if (ticksLeft <= 0) {
      context.assertTrue(false, failure);
    } else {
      context.waitAndRun(1, () -> when(context, ticksLeft - 1, condition, failure, then));
    }
  }
}
