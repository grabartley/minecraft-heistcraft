package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.awareness.NoticeRules.Facts;
import com.grahambartley.heistcraft.awareness.NoticeRules.Tells;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NoticeRulesTest {

  private static final double RATE = 200.0;
  private static final Tells ALL_TELLS = new Tells(true, true, true, true, true);

  private static Facts facts(
      final boolean crime, final boolean inStructure, final HeatBand band, final boolean intact) {
    return new Facts(crime, inStructure, band, intact, true, false, false, Tells.NONE);
  }

  @Test
  @DisplayName("being seen with nothing to notice fills nothing")
  void beingSeenIsNotACrime() {
    final Facts seen = facts(false, true, HeatBand.QUIET, false);
    assertEquals(0, NoticeRules.sources(seen));
    assertEquals(0.0, NoticeRules.perSecond(seen, RATE, 100, 100));
  }

  @Test
  @DisplayName("a crime fills at the notice rate scaled by notice speed")
  void crimeFillsAtTheRate() {
    final Facts crime = facts(true, true, HeatBand.QUIET, false);
    assertEquals(RATE, NoticeRules.perSecond(crime, RATE, 100, 100));
    assertEquals(RATE * 4, NoticeRules.perSecond(crime, RATE, 400, 100));
    assertEquals(RATE / 4, NoticeRules.perSecond(crime, RATE, 25, 100));
  }

  @Test
  @DisplayName("inside a structure at stirring, an undisguised player draws notice")
  void stirringNoticesTheUndisguised() {
    assertEquals(1, NoticeRules.sources(facts(false, true, HeatBand.STIRRING, false)));
    assertEquals(0, NoticeRules.sources(facts(false, true, HeatBand.STIRRING, true)));
    assertEquals(0, NoticeRules.sources(facts(false, false, HeatBand.STIRRING, false)));
  }

  @Test
  @DisplayName("sources that apply at once add up")
  void sourcesAddUp() {
    final Facts both = facts(true, true, HeatBand.STIRRING, false);
    assertEquals(2, NoticeRules.sources(both));
    assertEquals(RATE * 2, NoticeRules.perSecond(both, RATE, 100, 100));
  }

  @ParameterizedTest
  @CsvSource({
    "true,true,false,1",
    "false,true,false,1",
    "true,true,true,0",
    "true,false,false,0",
    "false,false,false,0"
  })
  @DisplayName(
      "a Bailiff notices an undisguised player at any heat, but only on his own ground,"
          + " which is anywhere for a Bailiff with no vault")
  void bailiffNoticesOnlyOnHisGround(
      final boolean inStructure,
      final boolean bailiffsGround,
      final boolean intact,
      final int sources) {
    assertEquals(
        sources,
        NoticeRules.sources(
            new Facts(
                false,
                inStructure,
                HeatBand.QUIET,
                intact,
                true,
                bailiffsGround,
                false,
                Tells.NONE)));
  }

  @ParameterizedTest
  @CsvSource({
    "false,false,false,false,false,0",
    "true,false,false,false,false,5",
    "false,true,false,false,false,10",
    "false,false,true,false,false,15",
    "false,false,false,true,false,10",
    "false,false,false,false,true,8",
    "true,true,true,true,true,48"
  })
  @DisplayName("each tell adds its own rate")
  void tellsAddTheirRates(
      final boolean close,
      final boolean sprinting,
      final boolean armed,
      final boolean carryingLoot,
      final boolean staffOnly,
      final int rise) {
    assertEquals(
        rise,
        NoticeRules.tellsPerSecond(new Tells(close, sprinting, armed, carryingLoot, staffOnly)));
  }

  @Test
  @DisplayName("tells fill a member's awareness scaled by suspicion gain, not notice speed")
  void tellsScaleBySuspicionGain() {
    final Facts disguised =
        new Facts(false, true, HeatBand.QUIET, true, true, false, false, ALL_TELLS);
    assertEquals(48.0, NoticeRules.perSecond(disguised, RATE, 100, 100));
    assertEquals(48.0, NoticeRules.perSecond(disguised, RATE, 400, 100));
    assertEquals(96.0, NoticeRules.perSecond(disguised, RATE, 100, 200));
  }

  @Test
  @DisplayName("only an intact disguise in front of a member shows tells")
  void tellsNeedAMemberAndAnIntactDisguise() {
    final Facts villager =
        new Facts(false, true, HeatBand.QUIET, true, false, false, false, ALL_TELLS);
    assertEquals(0.0, NoticeRules.perSecond(villager, RATE, 100, 100));
    final Facts burned =
        new Facts(false, false, HeatBand.QUIET, false, true, false, false, ALL_TELLS);
    assertEquals(0.0, NoticeRules.perSecond(burned, RATE, 100, 100));
  }

  @Test
  @DisplayName("at alarm inside the structure an undisguised player is noticed at once")
  void alarmIsInstant() {
    assertTrue(NoticeRules.instant(facts(false, true, HeatBand.ALARM, false)));
    assertTrue(NoticeRules.instant(facts(false, true, HeatBand.FAILSAFE, false)));
    assertFalse(NoticeRules.instant(facts(false, true, HeatBand.ALARM, true)));
    assertFalse(NoticeRules.instant(facts(false, false, HeatBand.ALARM, false)));
    assertFalse(NoticeRules.instant(facts(true, true, HeatBand.STIRRING, false)));
  }

  @Test
  @DisplayName("a golem's grudge draws notice anywhere, disguised or not")
  void aGrudgeDrawsNotice() {
    final Facts grudge =
        new Facts(false, false, HeatBand.QUIET, true, false, false, true, Tells.NONE);
    assertEquals(1, NoticeRules.sources(grudge));
    assertEquals(RATE, NoticeRules.perSecond(grudge, RATE, 100, 100));
  }
}
