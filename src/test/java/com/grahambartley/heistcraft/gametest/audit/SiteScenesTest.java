package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SiteScenesTest {

  private static final AuditCell OAK =
      Sketch.cell("minecraft:oak_door", "facing", "north", "half", "lower", "open", "false");
  private static final AuditCell IRON =
      Sketch.cell("minecraft:iron_door", "facing", "north", "half", "lower", "open", "false");
  private static final AuditCell HATCH =
      Sketch.cell("minecraft:oak_trapdoor", "half", "bottom", "open", "false");
  private static final AuditCell SHUTTER =
      Sketch.cell("heistcraft:vault_shutter", "facing", "east");

  private static Sketch sketch() {
    return new Sketch().use('d', OAK).use('i', IRON).use('t', HATCH).use('s', SHUTTER);
  }

  @Test
  @DisplayName("a wooden door opens by hand and an iron one does not")
  void hingesOpenByMaterial() {
    final AuditGrid open = SiteScenes.open(sketch().layer(1, "di").site());
    assertEquals("true", open.at(0, 1, 0).property("open"));
    assertEquals("false", open.at(1, 1, 0).property("open"));
  }

  @Test
  @DisplayName("a wooden hatch over a ladder opens")
  void aHatchOverALadderOpens() {
    final AuditGrid open = SiteScenes.open(sketch().layer(1, "H").layer(2, "t").site());
    assertEquals("true", open.at(0, 2, 0).property("open"));
  }

  @Test
  @DisplayName("sealed doors are open in the open scene and walls in the shut scene")
  void sealedDoors() {
    final AuditSite site =
        sketch().layer(1, "#").sealed(new SealedOpening(0, 1, 0, "south", 1, 1)).site();
    assertFalse(SiteScenes.open(site).at(0, 1, 0).hasBody());
    assertTrue(SiteScenes.doorsShut(site).at(0, 1, 0).shape().isFull());
  }

  @Test
  @DisplayName("at alarm shutters lower and cages fill, except where the way out is kept clear")
  void alarmDropsBarriers() {
    final AuditSite site =
        sketch()
            .layer(1, "s.......s")
            .fixture(VaultFixture.SHUTTER, 0, 1, 0)
            .fixture(VaultFixture.SHUTTER, 8, 1, 0)
            .fixture(VaultFixture.CAGE, 4, 1, 0)
            .fixture(VaultFixture.WAY_OUT, 7, 1, 0)
            .site();
    final AuditGrid alarm = SiteScenes.alarm(site);
    assertTrue(alarm.at(0, 1, 0).hasBody());
    assertFalse(alarm.at(8, 1, 0).hasBody());
    assertEquals("heistcraft:vault_cage", alarm.at(4, 1, 0).block());
  }
}
