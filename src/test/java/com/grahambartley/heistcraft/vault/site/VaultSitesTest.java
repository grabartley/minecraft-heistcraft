package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultSitesTest {

  private static final BlockPos IN_OPEN = new BlockPos(5, 5, 5);
  private static final BlockPos IN_RETIRED = new BlockPos(165, 5, 165);
  private static final VaultSite OPEN = site(0, 0);
  private static final VaultSite RETIRED = retired(site(10, 160));

  private final VaultSites sites = new VaultSites();

  VaultSitesTest() {
    sites.put(OPEN);
    sites.put(RETIRED);
  }

  @Test
  @DisplayName("a retired vault is still on record but never among the active ones")
  void activeSkipsRetired() {
    assertEquals(2, sites.all().size());
    assertEquals(List.of(OPEN), sites.active());
    assertEquals(Optional.of(OPEN), sites.activeAt(IN_OPEN));
    assertEquals(Optional.of(OPEN), sites.activeByKey(OPEN.key()));
    assertEquals(Optional.of(RETIRED), sites.at(IN_RETIRED));
    assertTrue(sites.activeAt(IN_RETIRED).isEmpty());
    assertTrue(sites.activeByKey(RETIRED.key()).isEmpty());
  }

  @Test
  @DisplayName("the latest record of a vault replaces an older copy a caller still holds")
  void latest() {
    final VaultSite changed = sites.updateRun(OPEN.key(), run -> run.withLastInside(40L));
    assertEquals(changed, sites.latest(OPEN));
    sites.remove(OPEN.key());
    assertEquals(OPEN, sites.latest(OPEN));
  }

  private static VaultSite site(final int chunk, final int corner) {
    return VaultSite.fresh(
        new ChunkPos(chunk, chunk),
        VaultTypes.BANK,
        new BlockBox(corner, 0, corner, corner + 10, 10, corner + 10),
        List.of(),
        new BlockPos(corner, 1, corner));
  }

  private static VaultSite retired(final VaultSite site) {
    return site.withRun(site.run().asRetired());
  }
}
