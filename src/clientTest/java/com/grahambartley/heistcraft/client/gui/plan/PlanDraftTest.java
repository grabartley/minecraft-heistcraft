package com.grahambartley.heistcraft.client.gui.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanDraftTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final Identifier DRILL = Identifier.of("heistcraft", "drill");
  private static final PlanChoices COMMITTED =
      new PlanChoices(
          Approach.CON,
          VaultWay.VENT,
          VaultWay.MAIN,
          Map.of(ADA, Role.WHEELMAN, BEN, Role.MUSCLE),
          List.of(DRILL));

  private static PlanDraft draft(
      final boolean leading, final List<VaultWay> ways, final PlanChoices committed) {
    return PlanDraft.of(
        new PlanSheet(
            BlockPos.ORIGIN,
            VaultTypes.MINT,
            leading,
            false,
            false,
            15,
            ways,
            List.of(new PlanSheet.Member(ADA, "Ada"), new PlanSheet.Member(BEN, "Ben")),
            Optional.ofNullable(committed)));
  }

  @Test
  @DisplayName("a new plan starts by the main door with a different role each")
  void fresh() {
    final PlanDraft draft = draft(true, List.of(VaultWay.MAIN), null);

    assertEquals(
        new PlanChoices(
            Approach.GHOST,
            VaultWay.MAIN,
            VaultWay.MAIN,
            Map.of(ADA, Role.values()[0], BEN, Role.values()[1]),
            List.of()),
        draft.choices());
  }

  @Test
  @DisplayName("a committed plan opens as it was left")
  void reopened() {
    assertEquals(
        COMMITTED, draft(true, List.of(VaultWay.MAIN, VaultWay.VENT), COMMITTED).choices());
  }

  @Test
  @DisplayName("a way the Blueprint no longer shows is dropped for the leader and kept for others")
  void wayNoLongerOffered() {
    assertEquals(VaultWay.MAIN, draft(true, List.of(VaultWay.MAIN), COMMITTED).wayIn());
    assertEquals(VaultWay.VENT, draft(false, List.of(VaultWay.MAIN), COMMITTED).wayIn());
  }

  @Test
  @DisplayName("ways and roles turn both ways and wrap round")
  void turning() {
    final PlanDraft draft = draft(true, List.of(VaultWay.MAIN, VaultWay.VENT), null);

    draft.turnWayIn(1);
    draft.turnWayOut(-1);
    draft.turnRole(ADA, -1);
    assertEquals(VaultWay.VENT, draft.wayIn());
    assertEquals(VaultWay.VENT, draft.wayOut());
    assertEquals(Role.values()[Role.values().length - 1], draft.roleOf(ADA).orElseThrow());

    draft.turnWayIn(1);
    draft.turnRole(ADA, 1);
    assertEquals(VaultWay.MAIN, draft.wayIn());
    assertEquals(Role.values()[0], draft.roleOf(ADA).orElseThrow());
  }

  @Test
  @DisplayName("a member the plan gave no role shows none, until the leader plans again")
  void roleNotGiven() {
    final PlanChoices withoutBen = COMMITTED.without(BEN);

    assertEquals(Optional.empty(), draft(false, List.of(VaultWay.MAIN), withoutBen).roleOf(BEN));
    assertEquals(
        Optional.of(Role.values()[1]), draft(true, List.of(VaultWay.MAIN), withoutBen).roleOf(BEN));
  }

  @Test
  @DisplayName("gear ticks on and off")
  void gear() {
    final PlanDraft draft = draft(true, List.of(VaultWay.MAIN), null);

    draft.toggleGear(DRILL);
    assertTrue(draft.brings(DRILL));
    draft.toggleGear(DRILL);
    assertFalse(draft.brings(DRILL));
  }
}
