package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.gametest.crew.CrewPlans;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrewPlanTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final CrewPlan PLAN =
      CrewPlans.withRoles(
          new DimensionKey(World.OVERWORLD, 1L), Map.of(ADA, Role.LOOKOUT, BEN, Role.MUSCLE));

  @Test
  @DisplayName("a member holds the role the plan gives them")
  void roleOf() {
    assertEquals(Optional.of(Role.LOOKOUT), PLAN.roleOf(ADA));
    assertEquals(Optional.empty(), PLAN.roleOf(new UUID(0, 3)));
  }

  @Test
  @DisplayName("a member who goes takes only their own role")
  void without() {
    assertEquals(Map.of(BEN, Role.MUSCLE), PLAN.without(ADA).choices().roles());
    assertEquals(PLAN.site(), PLAN.without(ADA).site());
    assertEquals(PLAN.run(), PLAN.without(ADA).run());
  }
}
