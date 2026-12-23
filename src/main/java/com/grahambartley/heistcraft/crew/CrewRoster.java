package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

public final class CrewRoster {

  private final Supplier<UUID> ids;
  private final Map<UUID, Crew> crews = new LinkedHashMap<>();
  private final Map<UUID, UUID> crewOfMember = new HashMap<>();

  public CrewRoster(final Supplier<UUID> ids) {
    this.ids = ids;
  }

  public Collection<Crew> all() {
    return List.copyOf(crews.values());
  }

  public Optional<Crew> crewOf(final UUID player) {
    return Optional.ofNullable(crewOfMember.get(player)).map(crews::get);
  }

  public List<UUID> membersWith(final UUID player) {
    return crewOf(player).map(Crew::members).orElse(List.of(player));
  }

  public Optional<Crew> byId(final UUID id) {
    return Optional.ofNullable(crews.get(id));
  }

  public Optional<Role> roleOf(final UUID player, final DimensionKey site) {
    return crewOf(player).flatMap(crew -> crew.planFor(site)).flatMap(plan -> plan.roleOf(player));
  }

  public void restore(final Crew crew) {
    if (crew.members().stream().anyMatch(crewOfMember::containsKey)) {
      throw new IllegalArgumentException("A player belongs to one crew at most: " + crew.id());
    }
    put(crew);
  }

  public CrewOutcome create(final UUID player) {
    if (crewOfMember.containsKey(player)) {
      return CrewOutcome.ALREADY_IN_CREW;
    }
    withdrawInvites(player);
    put(Crew.founded(ids.get(), player));
    return CrewOutcome.CREATED;
  }

  public CrewOutcome invite(final UUID leader, final UUID target, final int maxSize) {
    final Optional<Crew> led = led(leader);
    if (led.isEmpty()) {
      return notLeading(leader);
    }
    if (leader.equals(target)) {
      return CrewOutcome.TARGET_IS_SELF;
    }
    if (crewOfMember.containsKey(target)) {
      return CrewOutcome.TARGET_IN_CREW;
    }
    if (led.get().size() >= maxSize) {
      return CrewOutcome.CREW_FULL;
    }
    put(led.get().withInvite(target));
    return CrewOutcome.INVITED;
  }

  public CrewOutcome join(final UUID player, final UUID member, final int maxSize) {
    if (crewOfMember.containsKey(player)) {
      return CrewOutcome.ALREADY_IN_CREW;
    }
    final Optional<Crew> crew = crewOf(member);
    if (crew.isEmpty()) {
      return CrewOutcome.NO_SUCH_CREW;
    }
    if (!crew.get().invites(player)) {
      return CrewOutcome.NOT_INVITED;
    }
    if (crew.get().size() >= maxSize) {
      return CrewOutcome.CREW_FULL;
    }
    withdrawInvites(player);
    put(crews.get(crew.get().id()).withMember(player));
    return CrewOutcome.JOINED;
  }

  public CrewOutcome leave(final UUID player) {
    final Optional<Crew> crew = crewOf(player);
    if (crew.isEmpty()) {
      return CrewOutcome.NOT_IN_CREW;
    }
    return remove(crew.get(), player) ? CrewOutcome.LEFT : CrewOutcome.DISBANDED;
  }

  public CrewOutcome kick(final UUID leader, final UUID target) {
    final Optional<Crew> led = led(leader);
    if (led.isEmpty()) {
      return notLeading(leader);
    }
    if (leader.equals(target)) {
      return CrewOutcome.TARGET_IS_SELF;
    }
    if (!led.get().has(target)) {
      return CrewOutcome.TARGET_NOT_IN_CREW;
    }
    remove(led.get(), target);
    return CrewOutcome.KICKED;
  }

  public CrewOutcome commit(final UUID leader, final CrewPlan plan) {
    final Optional<Crew> led = led(leader);
    if (led.isEmpty()) {
      return notLeading(leader);
    }
    if (!led.get().members().containsAll(plan.choices().roles().keySet())) {
      return CrewOutcome.ROLE_FOR_STRANGER;
    }
    put(led.get().withPlan(plan));
    return CrewOutcome.COMMITTED;
  }

  public boolean dropPlans(final DimensionKey site) {
    final List<Crew> planned =
        crews.values().stream().filter(crew -> crew.planFor(site).isPresent()).toList();
    planned.forEach(crew -> put(crew.withoutPlan(site)));
    return !planned.isEmpty();
  }

  private Optional<Crew> led(final UUID leader) {
    return crewOf(leader).filter(crew -> crew.leader().equals(leader));
  }

  private void withdrawInvites(final UUID player) {
    for (final Crew crew : List.copyOf(crews.values())) {
      if (crew.invites(player)) {
        crews.put(crew.id(), crew.withoutInvite(player));
      }
    }
  }

  private boolean remove(final Crew crew, final UUID player) {
    crewOfMember.remove(player);
    final Optional<Crew> rest = crew.without(player);
    if (rest.isEmpty()) {
      crews.remove(crew.id());
      return false;
    }
    crews.put(crew.id(), rest.get());
    return true;
  }

  private void put(final Crew crew) {
    crews.put(crew.id(), crew);
    crew.members().forEach(member -> crewOfMember.put(member, crew.id()));
  }

  private CrewOutcome notLeading(final UUID player) {
    return crewOfMember.containsKey(player) ? CrewOutcome.NOT_LEADER : CrewOutcome.NOT_IN_CREW;
  }
}
