package com.grahambartley.moredoors.compat.emi;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import dev.emi.emi.api.EmiRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoreDoorsEmiPluginTest {

  @Test
  @DisplayName("registering contributes nothing to EMI while the mod has no info entries yet")
  void registeringContributesNothingYet() {
    final EmiRegistry registry = mock(EmiRegistry.class);

    new MoreDoorsEmiPlugin().register(registry);

    verifyNoInteractions(registry);
  }
}
