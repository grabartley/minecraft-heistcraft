package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;

public record CrewPlan(DimensionKey site, int run, PlanChoices choices) {

  public static final Codec<CrewPlan> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      DimensionKey.CODEC.fieldOf("site").forGetter(CrewPlan::site),
                      Codec.INT.fieldOf("run").forGetter(CrewPlan::run),
                      PlanChoices.CODEC.fieldOf("choices").forGetter(CrewPlan::choices))
                  .apply(instance, CrewPlan::new));

  public Optional<Role> roleOf(final UUID member) {
    return Optional.ofNullable(choices.roles().get(member));
  }

  public CrewPlan without(final UUID member) {
    return new CrewPlan(site, run, choices.without(member));
  }
}
