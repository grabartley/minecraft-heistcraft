package com.grahambartley.heistcraft.plan.board;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.plan.BlueprintBinding;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanCheckTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final UUID CAL = new UUID(0, 3);
  private static final Crew CREW = Crew.founded(new UUID(9, 9), ADA).withMember(BEN);
  private static final Identifier DRILL = Identifier.of("heistcraft", "drill");
  private static final Identifier DIRT = Identifier.of("minecraft", "dirt");
  private static final List<VaultWay> WAYS = List.of(VaultWay.MAIN, VaultWay.VENT);
  private static final Map<UUID, Role> ROLES = Map.of(ADA, Role.MASTERMIND, BEN, Role.MUSCLE);
  private static final BlueprintRecord BOUND =
      BlueprintRecord.BLANK.boundTo(
          new BlueprintBinding(new DimensionKey(World.OVERWORLD, 7L), VaultTypes.MINT, 0));
  private static final BlueprintRecord CASED =
      BOUND.withRoom(new CasedRoom(0, "mint.foundry", new BlockBox(0, 0, 0, 5, 5, 5), List.of()));

  private static Optional<PlanRefusal> check(
      final UUID planner,
      final VaultWay in,
      final VaultWay out,
      final Map<UUID, Role> roles,
      final Identifier gear) {
    return PlanCheck.choices(
        CREW,
        planner,
        new PlanChoices(Approach.GHOST, in, out, roles, List.of(gear)),
        WAYS,
        DRILL::equals);
  }

  @Test
  @DisplayName("a board takes only a bound Blueprint that is in date and has a room cased")
  void blueprint() {
    assertEquals(Optional.of(PlanRefusal.UNBOUND), PlanCheck.blueprint(BlueprintRecord.BLANK));
    assertEquals(Optional.of(PlanRefusal.NOTHING_CASED), PlanCheck.blueprint(BOUND));
    assertEquals(
        Optional.of(PlanRefusal.OUT_OF_DATE), PlanCheck.blueprint(CASED.checkedAgainst(1)));
    assertEquals(Optional.empty(), PlanCheck.blueprint(CASED));
  }

  @Test
  @DisplayName("a side way is offered once the room it opens into is cased")
  void waysOffered() {
    final VaultSite site =
        VaultSite.fresh(
                new ChunkPos(1, 2),
                VaultTypes.MINT,
                new BlockBox(0, 0, 0, 20, 10, 20),
                List.of(),
                new BlockPos(19, 1, 19))
            .withFixture(VaultWay.VENT.marker(), new BlockPos(3, 1, 3))
            .withFixture(VaultWay.SEA_DOOR.marker(), new BlockPos(9, 1, 9));

    assertEquals(List.of(VaultWay.MAIN), PlanCheck.waysOffered(site, BOUND));
    assertEquals(List.of(VaultWay.MAIN, VaultWay.VENT), PlanCheck.waysOffered(site, CASED));
  }

  @Test
  @DisplayName("a full plan from the leader passes")
  void passes() {
    assertEquals(Optional.empty(), check(ADA, VaultWay.VENT, VaultWay.MAIN, ROLES, DRILL));
  }

  @Test
  @DisplayName("only the leader commits")
  void leaderOnly() {
    assertEquals(
        Optional.of(PlanRefusal.NOT_LEADER),
        check(BEN, VaultWay.VENT, VaultWay.MAIN, ROLES, DRILL));
  }

  @Test
  @DisplayName("both ways must be on offer")
  void waysMustBeOffered() {
    final Optional<PlanRefusal> unknown = Optional.of(PlanRefusal.WAY_UNKNOWN);
    assertEquals(unknown, check(ADA, VaultWay.SEA_DOOR, VaultWay.MAIN, ROLES, DRILL));
    assertEquals(unknown, check(ADA, VaultWay.MAIN, VaultWay.SEA_DOOR, ROLES, DRILL));
  }

  @Test
  @DisplayName("every member needs a role, and nobody else may hold one")
  void rolesCoverTheCrew() {
    assertEquals(
        Optional.of(PlanRefusal.ROLE_MISSING),
        check(ADA, VaultWay.MAIN, VaultWay.MAIN, Map.of(ADA, Role.LOOKOUT), DRILL));
    assertEquals(
        Optional.of(PlanRefusal.ROLE_FOR_STRANGER),
        check(
            ADA,
            VaultWay.MAIN,
            VaultWay.MAIN,
            Map.of(ADA, Role.LOOKOUT, BEN, Role.MUSCLE, CAL, Role.MUSCLE),
            DRILL));
  }

  @Test
  @DisplayName("the gear list holds heist gear only")
  void gear() {
    assertEquals(
        Optional.of(PlanRefusal.GEAR_UNKNOWN),
        check(ADA, VaultWay.MAIN, VaultWay.MAIN, ROLES, DIRT));
  }
}
