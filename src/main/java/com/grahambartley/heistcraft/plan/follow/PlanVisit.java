package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.vault.site.VaultWay;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record PlanVisit(
    boolean inside,
    boolean away,
    boolean outdoors,
    Optional<VaultWay> entry,
    Optional<VaultWay> wentInBy,
    Set<VaultWay> ways,
    boolean strayed,
    int carried,
    int banked,
    boolean alarmed,
    boolean coverBlown) {

  public static final Codec<PlanVisit> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.BOOL.fieldOf("inside").forGetter(PlanVisit::inside),
                      Codec.BOOL.fieldOf("away").forGetter(PlanVisit::away),
                      Codec.BOOL.fieldOf("outdoors").forGetter(PlanVisit::outdoors),
                      VaultWay.CODEC.optionalFieldOf("entry").forGetter(PlanVisit::entry),
                      VaultWay.CODEC.optionalFieldOf("went_in_by").forGetter(PlanVisit::wentInBy),
                      VaultWay.CODEC
                          .listOf()
                          .<Set<VaultWay>>xmap(Set::copyOf, List::copyOf)
                          .fieldOf("ways")
                          .forGetter(PlanVisit::ways),
                      Codec.BOOL.fieldOf("strayed").forGetter(PlanVisit::strayed),
                      Codec.INT.fieldOf("carried").forGetter(PlanVisit::carried),
                      Codec.INT.fieldOf("banked").forGetter(PlanVisit::banked),
                      Codec.BOOL.fieldOf("alarmed").forGetter(PlanVisit::alarmed),
                      Codec.BOOL.fieldOf("cover_blown").forGetter(PlanVisit::coverBlown))
                  .apply(instance, PlanVisit::new));

  public PlanVisit {
    ways = Set.copyOf(ways);
  }

  public static PlanVisit begun(final boolean fromOutside) {
    return begun(true, false, fromOutside, Optional.empty(), Optional.empty());
  }

  private static PlanVisit begun(
      final boolean inside,
      final boolean away,
      final boolean outdoors,
      final Optional<VaultWay> entry,
      final Optional<VaultWay> wentInBy) {
    return new PlanVisit(
        inside, away, outdoors, entry, wentInBy, Set.of(), false, 0, 0, false, false);
  }

  public int emeralds() {
    return carried + banked;
  }

  public boolean present() {
    return inside && !away;
  }

  public boolean beenIn() {
    return wentInBy.isPresent() || !ways.isEmpty() || strayed;
  }

  public boolean cameOnlyBy(final VaultWay way) {
    return !strayed
        && (ways.isEmpty()
            ? wentInBy.or(() -> entry).equals(Optional.of(way))
            : ways.equals(Set.of(way)));
  }

  public PlanVisit walkedOn(final Optional<VaultWay> beside, final boolean outOfDoors) {
    final boolean crossing = outdoors || outOfDoors;
    final Optional<VaultWay> by = crossing ? beside.or(() -> entry) : entry;
    return new PlanVisit(
        inside,
        away,
        outOfDoors || crossing && beside.isEmpty(),
        by,
        crossing || beside.isPresent() ? wentInBy : by.or(() -> wentInBy),
        ways,
        strayed,
        carried,
        banked,
        alarmed,
        coverBlown);
  }

  public PlanVisit reachedTheVault() {
    final Set<VaultWay> used = new HashSet<>(ways);
    entry.ifPresent(used::add);
    return new PlanVisit(
        inside,
        away,
        outdoors,
        entry,
        wentInBy,
        used,
        strayed || entry.isEmpty(),
        carried,
        banked,
        alarmed,
        coverBlown);
  }

  public PlanVisit taking(final int more) {
    final PlanVisit settled = inside || ways.isEmpty() ? reachedTheVault() : this;
    return inside
        ? settled.withTake(carried + more, banked)
        : settled.withTake(carried, banked + more);
  }

  public PlanVisit seeing(final boolean alarm, final boolean blown) {
    return new PlanVisit(
        inside,
        away,
        outdoors,
        entry,
        wentInBy,
        ways,
        strayed,
        carried,
        banked,
        alarmed || alarm,
        coverBlown || blown);
  }

  public PlanVisit cameBack() {
    return placed(true, false, outdoors);
  }

  public PlanVisit loggedOut() {
    return placed(inside, true, outdoors);
  }

  public PlanVisit left() {
    return placed(false, false, true).withTake(0, emeralds());
  }

  public PlanVisit startedOver() {
    return begun(inside, away, outdoors, entry, wentInBy);
  }

  public PlanVisit lostTake() {
    return withTake(0, banked);
  }

  private PlanVisit placed(
      final boolean nowInside, final boolean nowAway, final boolean nowOutdoors) {
    return new PlanVisit(
        nowInside,
        nowAway,
        nowOutdoors,
        entry,
        wentInBy,
        ways,
        strayed,
        carried,
        banked,
        alarmed,
        coverBlown);
  }

  private PlanVisit withTake(final int nowCarried, final int nowBanked) {
    return new PlanVisit(
        inside,
        away,
        outdoors,
        entry,
        wentInBy,
        ways,
        strayed,
        nowCarried,
        nowBanked,
        alarmed,
        coverBlown);
  }
}
