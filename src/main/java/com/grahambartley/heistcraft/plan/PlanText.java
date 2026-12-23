package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.plan.board.PlanRefusal;
import com.grahambartley.heistcraft.plan.follow.PlanVerdict;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Optional;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class PlanText {

  private static final String PREFIX = "heistcraft.plan.";

  private PlanText() {}

  public static Text of(final String suffix, final Object... args) {
    return Text.translatable(PREFIX + suffix, args);
  }

  public static Text approach(final Approach approach) {
    return of("approach." + approach.asString());
  }

  public static Text approachHint(final Approach approach) {
    return of("approach." + approach.asString() + ".hint");
  }

  public static Text way(final VaultWay way) {
    return of("way." + way.asString());
  }

  public static Text role(final Optional<Role> role) {
    return of(role.map(given -> "role." + given.asString()).orElse("screen.no_role"));
  }

  public static Text refused(final PlanRefusal refusal) {
    return of("refused." + refusal.key());
  }

  public static Text committed(final Text leader, final Text structure, final PlanChoices choices) {
    return of("committed", leader, structure, approach(choices.approach()), way(choices.wayIn()))
        .copy()
        .formatted(Formatting.GRAY);
  }

  public static Text verdict(final PlanVerdict verdict) {
    return of(verdict.key())
        .copy()
        .formatted(verdict == PlanVerdict.FOLLOWED ? Formatting.GREEN : Formatting.GRAY);
  }

  public static Text missing(final List<String> members) {
    return of("missing", String.join(", ", members)).copy().formatted(Formatting.GRAY);
  }

  public static Text bonus(final int emeralds) {
    return of("bonus", emeralds).copy().formatted(Formatting.GREEN);
  }
}
