package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.passive.Cuts;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.List;

public final class NoticeRules {

  public static final double CLOSE_REACH = 4.0;
  public static final int CLOSE_PER_SECOND = 5;
  public static final int SPRINTING_PER_SECOND = 10;
  public static final int ARMED_PER_SECOND = 15;
  public static final int LOOT_BAG_PER_SECOND = 10;
  public static final int STAFF_ONLY_PER_SECOND = 8;
  public static final int RECOGNISED_TIMES = 2;
  private static final double PERCENT = 100.0;

  private NoticeRules() {}

  public static boolean instant(final Facts facts) {
    return facts.inStructure() && facts.band().atLeast(HeatBand.ALARM) && !facts.intact();
  }

  public static int sources(final Facts facts) {
    int sources = facts.crime() ? 1 : 0;
    if (facts.inStructure() && facts.band().atLeast(HeatBand.STIRRING) && !facts.intact()) {
      sources++;
    }
    if (facts.bailiffsGround() && !facts.intact()) {
      sources++;
    }
    return sources;
  }

  public static double tellsPerSecond(final Tells tells) {
    double rise = tells.sprinting() + tells.staffOnly();
    if (tells.close()) {
      rise += CLOSE_PER_SECOND;
    }
    if (tells.armed()) {
      rise += ARMED_PER_SECOND;
    }
    if (tells.carryingLoot()) {
      rise += LOOT_BAG_PER_SECOND;
    }
    return rise * Cuts.left(tells.cuts());
  }

  public static double perSecond(
      final Facts facts, final double noticeRate, final int noticeSpeed, final int suspicionGain) {
    final int times = facts.recognised() && !facts.intact() ? RECOGNISED_TIMES : 1;
    final double notice = sources(facts) * times * noticeRate * noticeSpeed / PERCENT;
    final double tells =
        facts.member() && facts.intact()
            ? tellsPerSecond(facts.tells()) * suspicionGain / PERCENT
            : 0.0;
    return notice + tells;
  }

  public record Facts(
      boolean crime,
      boolean inStructure,
      HeatBand band,
      boolean intact,
      boolean member,
      boolean bailiffsGround,
      boolean recognised,
      Tells tells) {}

  public record Tells(
      boolean close,
      double sprinting,
      boolean armed,
      boolean carryingLoot,
      double staffOnly,
      List<Double> cuts) {

    public static final Tells NONE = new Tells(false, 0.0, false, false, 0.0, List.of());

    public Tells {
      cuts = List.copyOf(cuts);
    }

    public Tells from(final double distance) {
      return new Tells(distance <= CLOSE_REACH, sprinting, armed, carryingLoot, staffOnly, cuts);
    }
  }
}
