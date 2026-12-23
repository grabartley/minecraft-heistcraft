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
    boolean outdoors,
    Optional<VaultWay> entry,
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
                      Codec.BOOL.fieldOf("outdoors").forGetter(PlanVisit::outdoors),
                      VaultWay.CODEC.optionalFieldOf("entry").forGetter(PlanVisit::entry),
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
    return new PlanVisit(true, fromOutside, Optional.empty(), Set.of(), false, 0, 0, false, false);
  }

  public int emeralds() {
    return carried + banked;
  }

  public boolean cameOnlyBy(final VaultWay way) {
    return !strayed && (ways.isEmpty() ? entry.equals(Optional.of(way)) : ways.equals(Set.of(way)));
  }

  public PlanVisit walkedOn(final Optional<VaultWay> beside, final boolean openSky) {
    final boolean crossing = outdoors || openSky;
    return new PlanVisit(
        inside,
        openSky || crossing && beside.isEmpty(),
        crossing ? beside.or(() -> entry) : entry,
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
        outdoors,
        entry,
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
        outdoors,
        entry,
        ways,
        strayed,
        carried,
        banked,
        alarmed || alarm,
        coverBlown || blown);
  }

  public PlanVisit cameBack() {
    return placed(true, outdoors);
  }

  public PlanVisit left() {
    return placed(false, true).withTake(0, emeralds());
  }

  public PlanVisit lostTake() {
    return withTake(0, banked);
  }

  private PlanVisit placed(final boolean nowInside, final boolean nowOutdoors) {
    return new PlanVisit(
        nowInside, nowOutdoors, entry, ways, strayed, carried, banked, alarmed, coverBlown);
  }

  private PlanVisit withTake(final int nowCarried, final int nowBanked) {
    return new PlanVisit(
        inside, outdoors, entry, ways, strayed, nowCarried, nowBanked, alarmed, coverBlown);
  }
}
