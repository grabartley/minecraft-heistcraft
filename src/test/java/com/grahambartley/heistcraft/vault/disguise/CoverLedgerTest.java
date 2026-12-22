package com.grahambartley.heistcraft.vault.disguise;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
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
  @DisplayName("a player with no entry is not burned")
  void unknownIsNotBurned() {
    assertFalse(new CoverLedger().burned(SITE, ANNA));
  }

  @Test
  @DisplayName("a burned cover is kept per site and per player")
  void keptPerVisit() {
    final CoverLedger ledger = new CoverLedger();
    ledger.burn(SITE, ANNA);
    assertTrue(ledger.burned(SITE, ANNA));
    assertFalse(ledger.burned(SITE, BEN));
    assertFalse(ledger.burned(OTHER_SITE, ANNA));
  }

  @Test
  @DisplayName("burning marks the ledger for saving, and burning again does not")
  void marksDirtyOnlyOnChange() {
    final CoverLedger ledger = new CoverLedger();
    ledger.burn(SITE, ANNA);
    assertTrue(ledger.isDirty());
    ledger.setDirty(false);
    ledger.burn(SITE, ANNA);
    assertFalse(ledger.isDirty());
  }

  @Test
  @DisplayName("clearing a site forgets only that site's burned covers")
  void clearForgetsOneSite() {
    final CoverLedger ledger = new CoverLedger();
    ledger.burn(SITE, ANNA);
    ledger.burn(OTHER_SITE, ANNA);
    ledger.clear(SITE);
    assertFalse(ledger.burned(SITE, ANNA));
    assertTrue(ledger.burned(OTHER_SITE, ANNA));
  }

  @Test
  @DisplayName("burned covers survive a save and load")
  void survivesSaving() {
    final CoverLedger ledger = new CoverLedger();
    ledger.burn(SITE, ANNA);
    ledger.burn(OTHER_SITE, BEN);
    final CoverLedger loaded = CoverLedger.read(ledger.writeNbt(new NbtCompound(), null), null);
    assertTrue(loaded.burned(SITE, ANNA));
    assertTrue(loaded.burned(OTHER_SITE, BEN));
    assertFalse(loaded.burned(SITE, BEN));
  }

  @Test
  @DisplayName("an older save keeps its burned covers and drops the old suspicion")
  void readsOlderSaves() {
    final NbtList lines = new NbtList();
    lines.addAll(List.of(oldLine(SITE, ANNA, 1000, true), oldLine(SITE, BEN, 420, false)));
    final NbtCompound saved = new NbtCompound();
    saved.put("covers", lines);
    final CoverLedger loaded = CoverLedger.read(saved, null);
    assertTrue(loaded.burned(SITE, ANNA));
    assertFalse(loaded.burned(SITE, BEN));
  }

  private static NbtElement oldLine(
      final long site, final UUID player, final int suspicion, final boolean burned) {
    final NbtCompound cover = new NbtCompound();
    cover.putInt("suspicion", suspicion);
    cover.putBoolean("burned", burned);
    final NbtCompound line = new NbtCompound();
    line.putLong("site", site);
    line.put("player", NbtHelper.fromUuid(player));
    line.put("cover", cover);
    return line;
  }
}
