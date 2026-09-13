package com.grahambartley.moredoors.compat.emi;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import dev.emi.emi.api.EmiRegistry;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoreDoorsEmiPluginTest {

  @Test
  @DisplayName("a client with no doors registered yet contributes nothing rather than throwing")
  void noDoorsContributesNothing() {
    final EmiRegistry registry = mock(EmiRegistry.class);

    new MoreDoorsEmiPlugin(List::of).register(registry);

    verifyNoInteractions(registry);
  }
}
