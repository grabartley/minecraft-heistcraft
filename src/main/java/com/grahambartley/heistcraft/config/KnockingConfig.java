package com.grahambartley.heistcraft.config;

import java.util.function.UnaryOperator;

public record KnockingConfig(KnockConfig knocks, DoorbellConfig doorbells) {

  public static final KnockingConfig DEFAULT =
      new KnockingConfig(KnockConfig.DEFAULT, DoorbellConfig.DEFAULT);

  public KnockingConfig {
    knocks = knocks == null ? KnockConfig.DEFAULT : knocks;
    doorbells = doorbells == null ? DoorbellConfig.DEFAULT : doorbells;
  }

  public KnockingConfig withKnocks(final UnaryOperator<KnockConfig> change) {
    return new KnockingConfig(change.apply(knocks), doorbells);
  }

  public KnockingConfig withDoorbells(final UnaryOperator<DoorbellConfig> change) {
    return new KnockingConfig(knocks, change.apply(doorbells));
  }
}
