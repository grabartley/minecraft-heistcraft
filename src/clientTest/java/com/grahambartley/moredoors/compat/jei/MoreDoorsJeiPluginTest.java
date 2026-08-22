package com.grahambartley.moredoors.compat.jei;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoreDoorsJeiPluginTest {

  @Test
  @DisplayName("the plugin uid is namespaced to the mod, so JEI cannot collide it with another mod")
  void pluginUidIsNamespacedToTheMod() {
    assertEquals(
        Identifier.of(MoreDoors.MOD_ID, "jei_plugin"), new MoreDoorsJeiPlugin().getPluginUid());
  }

  @Test
  @DisplayName("every instance reports the same uid, so repeated JEI reloads stay stable")
  void pluginUidIsStableAcrossInstances() {
    assertSame(new MoreDoorsJeiPlugin().getPluginUid(), new MoreDoorsJeiPlugin().getPluginUid());
  }
}
