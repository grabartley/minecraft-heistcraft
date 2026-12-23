package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.vault.site.VaultWay;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Uuids;

public record PlanVisit(
    UUID crew,
    Optional<VaultWay> wayIn,
    int emeralds,
    boolean alarmed,
    boolean coverBlown,
    boolean inside) {

  public static final Codec<PlanVisit> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("crew").forGetter(PlanVisit::crew),
                      VaultWay.CODEC.optionalFieldOf("way_in").forGetter(PlanVisit::wayIn),
                      Codec.INT.fieldOf("emeralds").forGetter(PlanVisit::emeralds),
                      Codec.BOOL.fieldOf("alarmed").forGetter(PlanVisit::alarmed),
                      Codec.BOOL.fieldOf("cover_blown").forGetter(PlanVisit::coverBlown),
                      Codec.BOOL.fieldOf("inside").forGetter(PlanVisit::inside))
                  .apply(instance, PlanVisit::new));

  public static PlanVisit begun(final UUID crew) {
    return new PlanVisit(crew, Optional.empty(), 0, false, false, true);
  }

  public PlanVisit cameInBy(final VaultWay way) {
    return wayIn.isPresent()
        ? this
        : new PlanVisit(crew, Optional.of(way), emeralds, alarmed, coverBlown, inside);
  }

  public PlanVisit seeing(final boolean alarm, final boolean blown) {
    return new PlanVisit(crew, wayIn, emeralds, alarmed || alarm, coverBlown || blown, inside);
  }

  public PlanVisit taking(final int more) {
    return new PlanVisit(crew, wayIn, emeralds + more, alarmed, coverBlown, inside);
  }

  public PlanVisit withoutTake() {
    return new PlanVisit(crew, wayIn, 0, alarmed, coverBlown, inside);
  }

  public PlanVisit withInside(final boolean updated) {
    return new PlanVisit(crew, wayIn, emeralds, alarmed, coverBlown, updated);
  }
}
