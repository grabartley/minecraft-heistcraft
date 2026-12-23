package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.util.Identifier;

public final class PlanCheck {

  private PlanCheck() {}

  public static Optional<PlanRefusal> blueprint(final BlueprintRecord record) {
    if (!record.isBound()) {
      return Optional.of(PlanRefusal.UNBOUND);
    }
    if (record.outOfDate()) {
      return Optional.of(PlanRefusal.OUT_OF_DATE);
    }
    return record.rooms().isEmpty() ? Optional.of(PlanRefusal.NOTHING_CASED) : Optional.empty();
  }

  public static List<VaultWay> waysOffered(final VaultSite site, final BlueprintRecord record) {
    return VaultWay.into(site).stream()
        .filter(
            way ->
                way == VaultWay.MAIN
                    || way.marks(site).stream()
                        .anyMatch(
                            mark ->
                                record.rooms().stream()
                                    .anyMatch(room -> room.box().contains(mark))))
        .toList();
  }

  public static Optional<PlanRefusal> choices(
      final Crew crew,
      final UUID planner,
      final PlanChoices choices,
      final List<VaultWay> ways,
      final Predicate<Identifier> gear) {
    if (!crew.leader().equals(planner)) {
      return Optional.of(PlanRefusal.NOT_LEADER);
    }
    if (!ways.contains(choices.wayIn()) || !ways.contains(choices.wayOut())) {
      return Optional.of(PlanRefusal.WAY_UNKNOWN);
    }
    final Set<UUID> planned = choices.roles().keySet();
    if (!planned.containsAll(crew.members())) {
      return Optional.of(PlanRefusal.ROLE_MISSING);
    }
    if (!crew.members().containsAll(planned)) {
      return Optional.of(PlanRefusal.ROLE_FOR_STRANGER);
    }
    return choices.gear().stream().allMatch(gear)
        ? Optional.empty()
        : Optional.of(PlanRefusal.GEAR_UNKNOWN);
  }
}
