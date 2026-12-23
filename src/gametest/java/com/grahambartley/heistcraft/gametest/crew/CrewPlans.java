package com.grahambartley.heistcraft.gametest.crew;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class CrewPlans {

  private CrewPlans() {}

  public static CrewPlan of(
      final DimensionKey site, final int run, final Approach approach, final VaultWay wayIn) {
    return new CrewPlan(
        site, run, new PlanChoices(approach, wayIn, VaultWay.MAIN, Map.of(), List.of()));
  }

  public static CrewPlan withRoles(final DimensionKey site, final Map<UUID, Role> roles) {
    return new CrewPlan(
        site, 0, new PlanChoices(Approach.GHOST, VaultWay.MAIN, VaultWay.MAIN, roles, List.of()));
  }
}
