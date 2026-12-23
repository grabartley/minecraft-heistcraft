package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.util.Uuids;

public final class PlanRunBook {

  public static final Codec<PlanRunBook> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      SiteVisits.CODEC.listOf().fieldOf("sites").forGetter(PlanRunBook::saved),
                      Codec.unboundedMap(Uuids.STRING_CODEC, Codec.INT)
                          .fieldOf("owed")
                          .forGetter(book -> Map.copyOf(book.owed)))
                  .apply(instance, PlanRunBook::restored));

  private final Map<DimensionKey, Map<UUID, PlanVisit>> visits = new HashMap<>();
  private final Map<UUID, Integer> owed = new HashMap<>();

  private boolean changed;

  public Set<DimensionKey> sites() {
    return Set.copyOf(visits.keySet());
  }

  public Map<UUID, PlanVisit> visitsTo(final DimensionKey site) {
    return Map.copyOf(visits.getOrDefault(site, Map.of()));
  }

  public Optional<PlanVisit> visit(final DimensionKey site, final UUID player) {
    return Optional.ofNullable(visits.getOrDefault(site, Map.of()).get(player));
  }

  public void enter(final DimensionKey site, final UUID crew, final UUID player) {
    final PlanVisit visit =
        visit(site, player)
            .filter(existing -> existing.crew().equals(crew))
            .map(existing -> existing.withInside(true))
            .orElseGet(() -> PlanVisit.begun(crew));
    write(site, player, visit);
  }

  public void update(
      final DimensionKey site, final UUID player, final UnaryOperator<PlanVisit> change) {
    visit(site, player).ifPresent(visit -> write(site, player, change.apply(visit)));
  }

  public Optional<Map<UUID, PlanVisit>> settle(final DimensionKey site, final Crew crew) {
    final Map<UUID, PlanVisit> ours = new HashMap<>(visitsTo(site));
    ours.entrySet()
        .removeIf(entry -> !crew.has(entry.getKey()) || !entry.getValue().crew().equals(crew.id()));
    if (ours.isEmpty() || ours.values().stream().anyMatch(PlanVisit::inside)) {
      return Optional.empty();
    }
    if (ours.values().stream().allMatch(visit -> visit.emeralds() == 0)) {
      ours.keySet().forEach(player -> forget(site, player));
      return Optional.empty();
    }
    if (!ours.keySet().containsAll(crew.members())) {
      return Optional.empty();
    }
    ours.keySet().forEach(player -> forget(site, player));
    return Optional.of(Map.copyOf(ours));
  }

  public void forget(final DimensionKey site, final UUID player) {
    final Map<UUID, PlanVisit> here = visits.get(site);
    if (here != null && here.remove(player) != null) {
      changed = true;
      if (here.isEmpty()) {
        visits.remove(site);
      }
    }
  }

  public void forget(final DimensionKey site) {
    changed |= visits.remove(site) != null;
  }

  public void owe(final UUID player, final int emeralds) {
    if (emeralds > 0) {
      owed.merge(player, emeralds, Integer::sum);
      changed = true;
    }
  }

  public int collect(final UUID player) {
    final Integer due = owed.remove(player);
    changed |= due != null;
    return due == null ? 0 : due;
  }

  public boolean takeChanged() {
    final boolean was = changed;
    changed = false;
    return was;
  }

  private void write(final DimensionKey site, final UUID player, final PlanVisit visit) {
    changed |=
        !visit.equals(visits.computeIfAbsent(site, key -> new HashMap<>()).put(player, visit));
  }

  private List<SiteVisits> saved() {
    return visits.entrySet().stream()
        .map(entry -> new SiteVisits(entry.getKey(), Map.copyOf(entry.getValue())))
        .toList();
  }

  private static PlanRunBook restored(final List<SiteVisits> sites, final Map<UUID, Integer> owed) {
    final PlanRunBook book = new PlanRunBook();
    sites.forEach(site -> book.visits.put(site.site(), new HashMap<>(site.visits())));
    book.owed.putAll(owed);
    return book;
  }

  private record SiteVisits(DimensionKey site, Map<UUID, PlanVisit> visits) {

    private static final Codec<SiteVisits> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        DimensionKey.CODEC.fieldOf("site").forGetter(SiteVisits::site),
                        Codec.unboundedMap(Uuids.STRING_CODEC, PlanVisit.CODEC)
                            .fieldOf("visits")
                            .forGetter(SiteVisits::visits))
                    .apply(instance, SiteVisits::new));
  }
}
