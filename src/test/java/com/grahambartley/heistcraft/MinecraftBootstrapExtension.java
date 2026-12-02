package com.grahambartley.heistcraft;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public final class MinecraftBootstrapExtension implements BeforeAllCallback, AfterAllCallback {

  private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
  private static final ExtensionContext.Namespace NAMESPACE =
      ExtensionContext.Namespace.create(MinecraftBootstrapExtension.class);

  @Override
  public void beforeAll(final ExtensionContext context) {
    bootstrapOnce();
    context.getStore(NAMESPACE).put(IntrusiveHolders.class, IntrusiveHolders.snapshot());
  }

  @Override
  public void afterAll(final ExtensionContext context) {
    final IntrusiveHolders before =
        context.getStore(NAMESPACE).remove(IntrusiveHolders.class, IntrusiveHolders.class);
    if (before != null) {
      before.releaseAddedSince();
    }
  }

  private static void bootstrapOnce() {
    if (!INITIALIZED.compareAndSet(false, true)) {
      return;
    }
    SharedConstants.createGameVersion();
    try {
      Bootstrap.initialize();
    } catch (final Throwable yarnMappedBootstrapVerifyErrorAfterRegistriesArePopulated) {
    }
  }
}
