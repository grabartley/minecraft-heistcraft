package com.grahambartley.heistcraft.vault.disguise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class CoverLedgerTest {

  private static final long SITE = 42L;
  private static final long OTHER_SITE = 7L;
  private static final UUID ANNA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
  private static final UUID BEN = UUID.fromString("00000000-0000-0000-0000-00000000000b");

  @Test
  @DisplayName("a player with no entry has a clear cover")
  void unknownIsClear() {
    assertEquals(PlayerCover.CLEAR, new CoverLedger().cover(SITE, ANNA));
  }

  @Test
  @DisplayName("covers are kept per site and per player")
  void keptPerVisit() {
    final CoverLedger ledger = new CoverLedger();
    ledger.update(SITE, ANNA, cover -> cover.withSuspicion(300));
    assertEquals(300, ledger.cover(SITE, ANNA).suspicionTenths());
    assertEquals(PlayerCover.CLEAR, ledger.cover(SITE, BEN));
    assertEquals(PlayerCover.CLEAR, ledger.cover(OTHER_SITE, ANNA));
  }

  @Test
  @DisplayName("a change marks the ledger for saving, and no change does not")
  void marksDirtyOnlyOnChange() {
    final CoverLedger ledger = new CoverLedger();
    ledger.update(SITE, ANNA, cover -> cover);
    assertFalse(ledger.isDirty());
    ledger.update(SITE, ANNA, cover -> cover.withSuspicion(10));
    assertTrue(ledger.isDirty());
  }

  @Test
  @DisplayName("cooling lowers everyone at the site who is not being watched")
  void coolsTheUnwatched() {
    final CoverLedger ledger = new CoverLedger();
    ledger.update(SITE, ANNA, cover -> cover.withSuspicion(300));
    ledger.update(SITE, BEN, cover -> cover.withSuspicion(300));
    ledger.update(OTHER_SITE, BEN, cover -> cover.withSuspicion(300));
    ledger.coolAllBut(SITE, Set.of(ANNA));
    assertEquals(300, ledger.cover(SITE, ANNA).suspicionTenths());
    assertEquals(250, ledger.cover(SITE, BEN).suspicionTenths());
    assertEquals(300, ledger.cover(OTHER_SITE, BEN).suspicionTenths());
  }

  @Test
  @DisplayName("cooling never mends a burned cover")
  void coolingKeepsBurned() {
    final CoverLedger ledger = new CoverLedger();
    ledger.update(SITE, ANNA, PlayerCover::asBurned);
    for (int second = 0; second < 30; second++) {
      ledger.coolAllBut(SITE, Set.of());
    }
    assertTrue(ledger.cover(SITE, ANNA).burned());
  }

  @Test
  @DisplayName("clearing a site forgets only that site's covers")
  void clearForgetsOneSite() {
    final CoverLedger ledger = new CoverLedger();
    ledger.update(SITE, ANNA, PlayerCover::asBurned);
    ledger.update(OTHER_SITE, ANNA, cover -> cover.withSuspicion(200));
    ledger.clear(SITE);
    assertEquals(PlayerCover.CLEAR, ledger.cover(SITE, ANNA));
    assertEquals(200, ledger.cover(OTHER_SITE, ANNA).suspicionTenths());
  }

  @Test
  @DisplayName("covers survive a save and load")
  void survivesSaving() {
    final CoverLedger ledger = new CoverLedger();
    ledger.update(SITE, ANNA, PlayerCover::asBurned);
    ledger.update(OTHER_SITE, BEN, cover -> cover.withSuspicion(420));
    final NbtCompound saved = ledger.writeNbt(new NbtCompound(), null);
    final CoverLedger loaded = CoverLedger.read(saved, null);
    assertEquals(ledger.cover(SITE, ANNA), loaded.cover(SITE, ANNA));
    assertEquals(ledger.cover(OTHER_SITE, BEN), loaded.cover(OTHER_SITE, BEN));
  }
}
