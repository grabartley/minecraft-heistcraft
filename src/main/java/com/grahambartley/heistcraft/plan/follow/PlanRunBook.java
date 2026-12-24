package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

public final class PlanRunBook {

  public static final Codec<PlanRunBook> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(SitePage.CODEC.listOf().fieldOf("sites").forGetter(PlanRunBook::saved))
                  .apply(instance, PlanRunBook::restored));

  private final Map<DimensionKey, Map<PlanVisitor, PlanVisit>> visits = new HashMap<>();
  private final Map<DimensionKey, Set<PlanVisitor>> outside = new HashMap<>();

  private boolean changed;

  public Set<DimensionKey> sites() {
    return Set.copyOf(visits.keySet());
  }

  public Map<PlanVisitor, PlanVisit> visitsTo(final DimensionKey site) {
    return Map.copyOf(visits.getOrDefault(site, Map.of()));
  }

  public Optional<PlanVisit> visit(final DimensionKey site, final PlanVisitor visitor) {
    return Optional.ofNullable(visits.getOrDefault(site, Map.of()).get(visitor));
  }

  public void seenOutside(final DimensionKey site, final PlanVisitor visitor) {
    outside.computeIfAbsent(site, key -> new HashSet<>()).add(visitor);
  }

  public void enter(final DimensionKey site, final PlanVisitor visitor) {
    final boolean fromOutside = outside.getOrDefault(site, Set.of()).contains(visitor);
    if (fromOutside) {
      outside.get(site).remove(visitor);
    }
    write(
        site,
        visitor,
        visit(site, visitor)
            .map(PlanVisit::cameBack)
            .orElseGet(() -> PlanVisit.begun(fromOutside)));
  }

  public void update(
      final DimensionKey site, final PlanVisitor visitor, final UnaryOperator<PlanVisit> change) {
    visit(site, visitor).ifPresent(visit -> write(site, visitor, change.apply(visit)));
  }

  public void forgetCasing(final DimensionKey site, final UUID crew) {
    visitsOf(site, crew)
        .forEach(
            (player, visit) -> {
              final PlanVisitor visitor = new PlanVisitor(crew, player);
              if (visit.inside()) {
                write(site, visitor, visit.onlyCasedSoFar());
              } else {
                forget(site, visitor);
              }
            });
  }

  public boolean holdsTake(final DimensionKey site, final UUID crew) {
    return visitsOf(site, crew).values().stream().anyMatch(visit -> visit.take() > 0);
  }

  Set<UUID> notBeenIn(final DimensionKey site, final Crew crew) {
    final Map<UUID, PlanVisit> ours = visitsOf(site, crew.id());
    return crew.members().stream()
        .filter(member -> !ours.containsKey(member) || !ours.get(member).beenIn())
        .collect(Collectors.toUnmodifiableSet());
  }

  Set<UUID> visitors(final DimensionKey site, final UUID crew) {
    return visitsOf(site, crew).keySet();
  }

  List<PlanVisit> visitsBeenIn(final DimensionKey site, final UUID crew) {
    return visitsOf(site, crew).values().stream().filter(PlanVisit::beenIn).toList();
  }

  public void forget(final DimensionKey site, final UUID crew) {
    forget(site, (PlanVisitor visitor) -> visitor.crew().equals(crew));
  }

  private void forget(final DimensionKey site, final PlanVisitor gone) {
    forget(site, gone::equals);
  }

  private void forget(final DimensionKey site, final Predicate<PlanVisitor> gone) {
    final Map<PlanVisitor, PlanVisit> here = visits.get(site);
    if (here != null && here.keySet().removeIf(gone)) {
      changed = true;
      if (here.isEmpty()) {
        visits.remove(site);
      }
    }
  }

  public void forget(final DimensionKey site) {
    changed |= visits.remove(site) != null;
    outside.remove(site);
  }

  public boolean takeChanged() {
    final boolean was = changed;
    changed = false;
    return was;
  }

  private Map<UUID, PlanVisit> visitsOf(final DimensionKey site, final UUID crew) {
    return visits.getOrDefault(site, Map.of()).entrySet().stream()
        .filter(entry -> entry.getKey().crew().equals(crew))
        .collect(
            Collectors.toUnmodifiableMap(entry -> entry.getKey().player(), Map.Entry::getValue));
  }

  private void write(final DimensionKey site, final PlanVisitor visitor, final PlanVisit visit) {
    changed |=
        !visit.equals(visits.computeIfAbsent(site, key -> new HashMap<>()).put(visitor, visit));
  }

  private List<SitePage> saved() {
    return sites().stream()
        .map(
            site ->
                new SitePage(
                    site,
                    visitsTo(site).entrySet().stream()
                        .map(entry -> new SavedVisit(entry.getKey(), entry.getValue()))
                        .toList()))
        .toList();
  }

  private static PlanRunBook restored(final List<SitePage> pages) {
    final PlanRunBook book = new PlanRunBook();
    for (final SitePage page : pages) {
      page.visits().forEach(saved -> book.write(page.site(), saved.visitor(), saved.visit()));
    }
    book.changed = false;
    return book;
  }

  private record SavedVisit(PlanVisitor visitor, PlanVisit visit) {

    private static final Codec<SavedVisit> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        PlanVisitor.CODEC.fieldOf("visitor").forGetter(SavedVisit::visitor),
                        PlanVisit.CODEC.fieldOf("visit").forGetter(SavedVisit::visit))
                    .apply(instance, SavedVisit::new));
  }

  private record SitePage(DimensionKey site, List<SavedVisit> visits) {

    private static final Codec<SitePage> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        DimensionKey.CODEC.fieldOf("site").forGetter(SitePage::site),
                        SavedVisit.CODEC.listOf().fieldOf("visits").forGetter(SitePage::visits))
                    .apply(instance, SitePage::new));
  }
}
