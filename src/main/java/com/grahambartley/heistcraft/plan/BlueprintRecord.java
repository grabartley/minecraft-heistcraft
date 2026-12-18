package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record BlueprintRecord(
    Optional<BlueprintBinding> binding,
    boolean outOfDate,
    List<CasedRoom> rooms,
    List<GuardRoute> routes) {

  public static final BlueprintRecord BLANK =
      new BlueprintRecord(Optional.empty(), false, List.of(), List.of());

  public static final Codec<BlueprintRecord> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BlueprintBinding.CODEC
                          .optionalFieldOf("binding")
                          .forGetter(BlueprintRecord::binding),
                      Codec.BOOL
                          .optionalFieldOf("out_of_date", false)
                          .forGetter(BlueprintRecord::outOfDate),
                      CasedRoom.CODEC
                          .listOf()
                          .optionalFieldOf("rooms", List.of())
                          .forGetter(BlueprintRecord::rooms),
                      GuardRoute.CODEC
                          .listOf()
                          .optionalFieldOf("routes", List.of())
                          .forGetter(BlueprintRecord::routes))
                  .apply(instance, BlueprintRecord::new));

  public BlueprintRecord {
    rooms = List.copyOf(rooms);
    routes = List.copyOf(routes);
  }

  public boolean isBound() {
    return binding.isPresent();
  }

  public boolean isBoundTo(final DimensionKey site) {
    return binding.map(bound -> bound.site().equals(site)).orElse(false);
  }

  public boolean records() {
    return isBound() && !outOfDate;
  }

  public boolean hasCased(final int index) {
    return rooms.stream().anyMatch(room -> room.index() == index);
  }

  public BlueprintRecord boundTo(final BlueprintBinding bound) {
    return isBound() ? this : new BlueprintRecord(Optional.of(bound), false, List.of(), List.of());
  }

  public BlueprintRecord withRoom(final CasedRoom room) {
    if (!records() || hasCased(room.index())) {
      return this;
    }
    final List<CasedRoom> cased = new ArrayList<>(rooms);
    cased.add(room);
    cased.sort(Comparator.comparingInt(CasedRoom::index));
    return new BlueprintRecord(binding, false, cased, routes);
  }

  public BlueprintRecord withRoute(final GuardRoute route) {
    if (!records()) {
      return this;
    }
    final List<GuardRoute> drawn = new ArrayList<>(routes);
    drawn.removeIf(existing -> existing.guard().equals(route.guard()));
    drawn.add(route);
    return new BlueprintRecord(binding, false, rooms, drawn);
  }

  public BlueprintRecord checkedAgainst(final int siteRuns) {
    final boolean stale = binding.map(bound -> bound.run() != siteRuns).orElse(false);
    return stale && !outOfDate ? new BlueprintRecord(binding, true, rooms, routes) : this;
  }

  public BlueprintRecord restartedOn(final int siteRuns) {
    return new BlueprintRecord(
        binding.map(bound -> bound.onRun(siteRuns)), false, List.of(), List.of());
  }
}
