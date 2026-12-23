package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultPostingTest {

  private static final BlockBox BOX = new BlockBox(0, 0, 0, 8, 8, 8);
  private static final VaultSite SITE =
      VaultSite.fresh(new ChunkPos(1, 2), VaultTypes.BANK, BOX, List.of(BOX), BlockPos.ORIGIN);

  @ParameterizedTest
  @CsvSource({
    "0,0,false,false",
    "1,0,false,true",
    "0,1,false,false",
    "0,0,true,false",
    "1,0,true,true",
    "0,1,true,true"
  })
  @DisplayName("a re-arm stands down everyone, and a new alarm only those called out")
  void standsDownOnANewShift(
      final long armings, final long alarms, final boolean calledOut, final boolean expected) {
    final VaultPosting posting = calledOut ? VaultPosting.calledOutAt(SITE) : VaultPosting.at(SITE);
    VaultShift shift = SITE.shift();
    for (long arming = 0L; arming < armings; arming++) {
      shift = shift.nextArming();
    }
    for (long alarm = 0L; alarm < alarms; alarm++) {
      shift = shift.nextAlarm();
    }
    assertEquals(expected, posting.standsDown(Optional.of(SITE.withShift(shift))));
  }

  @Test
  @DisplayName("a posting is over when the vault re-arms or closes, not when an alarm ends")
  void overOnlyWithTheVault() {
    final VaultPosting posting = VaultPosting.calledOutAt(SITE);
    assertFalse(posting.isOver(Optional.of(SITE.withShift(SITE.shift().nextAlarm()))));
    assertTrue(posting.isOver(Optional.of(SITE.withShift(SITE.shift().nextArming()))));
    assertTrue(posting.isOver(Optional.of(SITE.withRun(SITE.run().asRetired()))));
    assertTrue(posting.isOver(Optional.empty()));
  }

  @Test
  @DisplayName("nobody stays at a site that is retired or gone")
  void aRetiredOrMissingSiteStandsEveryoneDown() {
    final VaultPosting posting = VaultPosting.at(SITE);
    assertFalse(posting.standsDown(Optional.of(SITE)));
    assertTrue(posting.standsDown(Optional.of(SITE.withRun(SITE.run().asRetired()))));
    assertTrue(posting.standsDown(Optional.empty()));
  }

  @Test
  @DisplayName("a posting can be called out after it is made")
  void callingOut() {
    assertEquals(VaultPosting.calledOutAt(SITE), VaultPosting.at(SITE).asCalledOut());
  }
}
