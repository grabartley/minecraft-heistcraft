package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GunOptionsTest {

  private static ConfigOption<HeistCraftConfig> gunDamage() {
    return GunOptions.section().option(GunOptions.GUN_DAMAGE).orElseThrow();
  }

  @Test
  @DisplayName("gun damage reads its own field")
  void readsItsField() {
    assertEquals(
        "250", gunDamage().displayValue(HeistCraftConfig.DEFAULT.withGuns(new GunConfig(250))));
  }

  @Test
  @DisplayName("gun damage defaults to 100 percent")
  void defaultsAsTheTableSays() {
    assertEquals("100", gunDamage().displayValue(HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("the section is the guns section and holds only gun damage")
  void sectionIsGuns() {
    assertEquals("guns", GunOptions.section().id());
    assertEquals("guns.gunDamage", GunOptions.GUN_DAMAGE);
    assertEquals(1, GunOptions.options().size());
  }
}
