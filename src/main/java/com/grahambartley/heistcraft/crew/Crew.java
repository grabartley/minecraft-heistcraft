package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Uuids;

public record Crew(
    UUID id, List<UUID> members, Set<UUID> invited, Map<DimensionKey, CrewPlan> plans) {

  public static final Codec<Crew> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("id").forGetter(Crew::id),
                      Uuids.CODEC
                          .listOf(1, Integer.MAX_VALUE)
                          .fieldOf("members")
                          .forGetter(Crew::members),
                      Uuids.CODEC
                          .listOf()
                          .<Set<UUID>>xmap(Set::copyOf, List::copyOf)
                          .fieldOf("invited")
                          .forGetter(Crew::invited),
                      CrewPlan.CODEC
                          .listOf()
                          .xmap(Crew::bySite, map -> List.copyOf(map.values()))
                          .fieldOf("plans")
                          .forGetter(Crew::plans))
                  .apply(instance, Crew::new));

  public Crew {
    if (members.isEmpty()) {
      throw new IllegalArgumentException("A crew has at least one member: " + id);
    }
    members = List.copyOf(members);
    invited = Set.copyOf(invited);
    plans = Map.copyOf(plans);
  }

  public static Crew founded(final UUID id, final UUID founder) {
    return new Crew(id, List.of(founder), Set.of(), Map.of());
  }

  public UUID leader() {
    return members.getFirst();
  }

  public int size() {
    return members.size();
  }

  public boolean has(final UUID player) {
    return members.contains(player);
  }

  public boolean invites(final UUID player) {
    return invited.contains(player);
  }

  public Optional<CrewPlan> planFor(final DimensionKey site) {
    return Optional.ofNullable(plans.get(site));
  }

  public Crew withInvite(final UUID player) {
    final Set<UUID> updated = new HashSet<>(invited);
    updated.add(player);
    return new Crew(id, members, updated, plans);
  }

  public Crew withoutInvite(final UUID player) {
    final Set<UUID> updated = new HashSet<>(invited);
    updated.remove(player);
    return new Crew(id, members, updated, plans);
  }

  public Crew withMember(final UUID player) {
    final List<UUID> joined = new ArrayList<>(members);
    joined.add(player);
    return new Crew(id, joined, invited, plans).withoutInvite(player);
  }

  public Optional<Crew> without(final UUID player) {
    final List<UUID> left = new ArrayList<>(members);
    left.remove(player);
    if (left.isEmpty()) {
      return Optional.empty();
    }
    final Map<DimensionKey, CrewPlan> kept = new HashMap<>();
    plans.forEach((site, plan) -> kept.put(site, plan.without(player)));
    return Optional.of(new Crew(id, left, invited, kept));
  }

  public Crew withPlan(final CrewPlan plan) {
    final Map<DimensionKey, CrewPlan> updated = new HashMap<>(plans);
    updated.put(plan.site(), plan);
    return new Crew(id, members, invited, updated);
  }

  public Crew withoutPlan(final DimensionKey site) {
    final Map<DimensionKey, CrewPlan> updated = new HashMap<>(plans);
    updated.remove(site);
    return new Crew(id, members, invited, updated);
  }

  private static Map<DimensionKey, CrewPlan> bySite(final List<CrewPlan> list) {
    final Map<DimensionKey, CrewPlan> map = new HashMap<>();
    list.forEach(plan -> map.put(plan.site(), plan));
    return map;
  }
}
