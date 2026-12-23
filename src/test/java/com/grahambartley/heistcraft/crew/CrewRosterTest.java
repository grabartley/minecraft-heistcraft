package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gametest.crew.CrewPlans;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrewRosterTest {

  private static final int MAX = 4;
  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final UUID CAL = new UUID(0, 3);
  private static final UUID DEE = new UUID(0, 4);
  private static final UUID EVE = new UUID(0, 5);
  private static final DimensionKey BANK = new DimensionKey(World.OVERWORLD, 7L);
  private static final DimensionKey MINT = new DimensionKey(World.OVERWORLD, 9L);

  private CrewRoster roster;

  @BeforeEach
  void setUp() {
    final AtomicLong next = new AtomicLong(100);
    roster = new CrewRoster(() -> new UUID(1, next.getAndIncrement()));
  }

  private void crewOf(final UUID leader, final UUID... members) {
    assertEquals(CrewOutcome.CREATED, roster.create(leader));
    for (final UUID member : members) {
      assertEquals(CrewOutcome.INVITED, roster.invite(leader, member, MAX));
      assertEquals(CrewOutcome.JOINED, roster.join(member, leader, MAX));
    }
  }

  private static CrewPlan plan(final DimensionKey site, final Map<UUID, Role> roles) {
    return new CrewPlan(
        site, 0, new PlanChoices(Approach.GHOST, VaultWay.MAIN, VaultWay.MAIN, roles, List.of()));
  }

  @Test
  @DisplayName("a player who creates a crew leads a crew of one")
  void createLeads() {
    assertEquals(CrewOutcome.CREATED, roster.create(ADA));

    final Crew crew = roster.crewOf(ADA).orElseThrow();
    assertEquals(ADA, crew.leader());
    assertEquals(1, crew.size());
  }

  @Test
  @DisplayName("a player belongs to one crew at a time")
  void oneCrewEach() {
    crewOf(ADA, BEN);

    assertEquals(CrewOutcome.ALREADY_IN_CREW, roster.create(BEN));
    assertEquals(CrewOutcome.ALREADY_IN_CREW, roster.create(ADA));
    assertEquals(1, roster.all().size());
  }

  @Test
  @DisplayName("joining takes an invite from the leader")
  void joinNeedsInvite() {
    roster.create(ADA);

    assertEquals(CrewOutcome.NOT_INVITED, roster.join(BEN, ADA, MAX));
    assertEquals(CrewOutcome.INVITED, roster.invite(ADA, BEN, MAX));
    assertEquals(CrewOutcome.JOINED, roster.join(BEN, ADA, MAX));
    assertEquals(List.of(ADA, BEN), roster.crewOf(BEN).orElseThrow().members());
    assertFalse(roster.crewOf(BEN).orElseThrow().invites(BEN));
  }

  @Test
  @DisplayName("only a leader invites and kicks")
  void onlyTheLeaderInvitesAndKicks() {
    crewOf(ADA, BEN);

    assertEquals(CrewOutcome.NOT_LEADER, roster.invite(BEN, CAL, MAX));
    assertEquals(CrewOutcome.NOT_LEADER, roster.kick(BEN, ADA));
    assertEquals(CrewOutcome.NOT_IN_CREW, roster.invite(CAL, DEE, MAX));
    assertEquals(CrewOutcome.NOT_IN_CREW, roster.kick(CAL, ADA));
  }

  @Test
  @DisplayName("a leader cannot invite or kick themselves")
  void notOnSelf() {
    roster.create(ADA);

    assertEquals(CrewOutcome.TARGET_IS_SELF, roster.invite(ADA, ADA, MAX));
    assertEquals(CrewOutcome.TARGET_IS_SELF, roster.kick(ADA, ADA));
  }

  @Test
  @DisplayName("a player already in a crew cannot be invited")
  void invitingACrewMember() {
    roster.create(ADA);
    roster.create(BEN);

    assertEquals(CrewOutcome.TARGET_IN_CREW, roster.invite(ADA, BEN, MAX));
  }

  @Test
  @DisplayName("an invited player who joins another crew first cannot join a second")
  void inviteeWhoJoinedElsewhere() {
    roster.create(ADA);
    roster.invite(ADA, CAL, MAX);
    roster.create(BEN);
    roster.invite(BEN, CAL, MAX);

    assertEquals(CrewOutcome.JOINED, roster.join(CAL, BEN, MAX));
    assertEquals(CrewOutcome.ALREADY_IN_CREW, roster.join(CAL, ADA, MAX));
  }

  @Test
  @DisplayName("joining someone in no crew fails")
  void noSuchCrew() {
    crewOf(ADA, BEN);

    assertEquals(CrewOutcome.NO_SUCH_CREW, roster.join(CAL, DEE, MAX));
  }

  @Test
  @DisplayName("an invite can be taken up by naming any member, so it outlives a leader change")
  void joinThroughAMember() {
    crewOf(ADA, BEN);
    roster.invite(ADA, CAL, MAX);
    roster.leave(ADA);

    assertEquals(CrewOutcome.NO_SUCH_CREW, roster.join(CAL, ADA, MAX));
    assertEquals(CrewOutcome.JOINED, roster.join(CAL, BEN, MAX));
    assertEquals(List.of(BEN, CAL), roster.crewOf(CAL).orElseThrow().members());
  }

  @Test
  @DisplayName("joining one crew withdraws every other invite, so a stale one cannot be used later")
  void joiningWithdrawsOtherInvites() {
    roster.create(ADA);
    roster.invite(ADA, CAL, MAX);
    roster.create(BEN);
    roster.invite(BEN, CAL, MAX);
    roster.join(CAL, BEN, MAX);
    roster.leave(CAL);

    assertFalse(roster.crewOf(ADA).orElseThrow().invites(CAL));
    assertEquals(CrewOutcome.NOT_INVITED, roster.join(CAL, ADA, MAX));
  }

  @Test
  @DisplayName("founding a crew withdraws the invites the founder held")
  void creatingWithdrawsInvites() {
    roster.create(ADA);
    roster.invite(ADA, CAL, MAX);
    roster.create(CAL);
    roster.leave(CAL);

    assertEquals(CrewOutcome.NOT_INVITED, roster.join(CAL, ADA, MAX));
  }

  @Test
  @DisplayName("a crew never grows past crewMaxSize")
  void maxSize() {
    crewOf(ADA, BEN);

    assertEquals(CrewOutcome.CREW_FULL, roster.invite(ADA, CAL, 2));
    assertEquals(CrewOutcome.INVITED, roster.invite(ADA, CAL, 3));
    assertEquals(CrewOutcome.INVITED, roster.invite(ADA, DEE, 3));
    assertEquals(CrewOutcome.JOINED, roster.join(CAL, ADA, 3));
    assertEquals(CrewOutcome.CREW_FULL, roster.join(DEE, ADA, 3));
    assertEquals(3, roster.crewOf(ADA).orElseThrow().size());
  }

  @Test
  @DisplayName("lowering crewMaxSize removes nobody")
  void lowerMaxKeepsMembers() {
    crewOf(ADA, BEN, CAL, DEE);

    assertEquals(CrewOutcome.CREW_FULL, roster.invite(ADA, EVE, 2));
    assertEquals(4, roster.crewOf(ADA).orElseThrow().size());
  }

  @Test
  @DisplayName("when the leader leaves, the member who joined first leads")
  void succession() {
    crewOf(ADA, BEN, CAL);

    assertEquals(CrewOutcome.LEFT, roster.leave(ADA));

    final Crew crew = roster.crewOf(CAL).orElseThrow();
    assertEquals(BEN, crew.leader());
    assertEquals(List.of(BEN, CAL), crew.members());
    assertTrue(roster.crewOf(ADA).isEmpty());
  }

  @Test
  @DisplayName("a crew is disbanded when its last member leaves")
  void lastOneOut() {
    crewOf(ADA, BEN);

    assertEquals(CrewOutcome.LEFT, roster.leave(BEN));
    assertEquals(CrewOutcome.DISBANDED, roster.leave(ADA));

    assertTrue(roster.all().isEmpty());
    assertEquals(CrewOutcome.NOT_IN_CREW, roster.leave(ADA));
  }

  @Test
  @DisplayName("a kicked member leaves the crew and its plans")
  void kick() {
    crewOf(ADA, BEN, CAL);
    roster.commit(ADA, CrewPlans.withRoles(BANK, Map.of(BEN, Role.LOCKSMITH, CAL, Role.LOOKOUT)));

    assertEquals(CrewOutcome.KICKED, roster.kick(ADA, BEN));

    assertTrue(roster.crewOf(BEN).isEmpty());
    assertEquals(Optional.empty(), roster.roleOf(BEN, BANK));
    assertEquals(Optional.of(Role.LOOKOUT), roster.roleOf(CAL, BANK));
    assertEquals(CrewOutcome.TARGET_NOT_IN_CREW, roster.kick(ADA, BEN));
  }

  @Test
  @DisplayName("a crew holds one committed plan per structure")
  void onePlanPerStructure() {
    crewOf(ADA, BEN);

    assertEquals(
        CrewOutcome.COMMITTED,
        roster.commit(ADA, CrewPlans.withRoles(BANK, Map.of(BEN, Role.MUSCLE))));
    assertEquals(
        CrewOutcome.COMMITTED,
        roster.commit(ADA, CrewPlans.withRoles(MINT, Map.of(BEN, Role.WHEELMAN))));
    assertEquals(
        CrewOutcome.COMMITTED,
        roster.commit(ADA, CrewPlans.withRoles(BANK, Map.of(BEN, Role.ENGINEER))));

    assertEquals(2, roster.crewOf(ADA).orElseThrow().plans().size());
    assertEquals(Optional.of(Role.ENGINEER), roster.roleOf(BEN, BANK));
    assertEquals(Optional.of(Role.WHEELMAN), roster.roleOf(BEN, MINT));
    assertEquals(Optional.empty(), roster.roleOf(ADA, BANK));
  }

  @Test
  @DisplayName("only the leader commits, and only to members")
  void commitRules() {
    crewOf(ADA, BEN);

    assertEquals(
        CrewOutcome.NOT_LEADER,
        roster.commit(BEN, CrewPlans.withRoles(BANK, Map.of(BEN, Role.MUSCLE))));
    assertEquals(CrewOutcome.NOT_IN_CREW, roster.commit(CAL, CrewPlans.withRoles(BANK, Map.of())));
    assertEquals(
        CrewOutcome.ROLE_FOR_STRANGER,
        roster.commit(ADA, CrewPlans.withRoles(BANK, Map.of(CAL, Role.MUSCLE))));
    assertTrue(roster.crewOf(ADA).orElseThrow().plans().isEmpty());
  }

  @Test
  @DisplayName("a player with no crew holds no role")
  void noCrewNoRole() {
    assertEquals(Optional.empty(), roster.roleOf(ADA, BANK));
  }

  @Test
  @DisplayName("a player with no crew is a crew of one")
  void membersWith() {
    crewOf(ADA, BEN);

    assertEquals(List.of(ADA, BEN), roster.membersWith(BEN));
    assertEquals(List.of(CAL), roster.membersWith(CAL));
  }

  @Test
  @DisplayName("a restored crew is found again by each member")
  void restore() {
    final Crew saved = new Crew(new UUID(2, 2), List.of(BEN, ADA), Set.of(CAL), Map.of());

    roster.restore(saved);

    assertEquals(Optional.of(saved), roster.crewOf(ADA));
    assertEquals(Optional.of(saved), roster.byId(saved.id()));
    assertEquals(CrewOutcome.JOINED, roster.join(CAL, BEN, MAX));
  }

  @Test
  @DisplayName("a save that puts a player in two crews is refused")
  void restoreRefusesOverlap() {
    roster.restore(new Crew(new UUID(2, 2), List.of(ADA), Set.of(), Map.of()));

    assertThrows(
        IllegalArgumentException.class,
        () -> roster.restore(new Crew(new UUID(2, 3), List.of(BEN, ADA), Set.of(), Map.of())));
  }

  @Test
  @DisplayName("a re-armed vault drops every crew's plan for it and keeps the rest")
  void dropPlans() {
    crewOf(ADA);
    crewOf(CAL);
    roster.commit(ADA, plan(BANK, Map.of(ADA, Role.MUSCLE)));
    roster.commit(ADA, plan(MINT, Map.of(ADA, Role.LOOKOUT)));
    roster.commit(CAL, plan(BANK, Map.of(CAL, Role.MUSCLE)));

    assertTrue(roster.dropPlans(BANK));

    assertEquals(Optional.empty(), roster.roleOf(ADA, BANK));
    assertEquals(Optional.empty(), roster.roleOf(CAL, BANK));
    assertEquals(Optional.of(Role.LOOKOUT), roster.roleOf(ADA, MINT));
    assertFalse(roster.dropPlans(BANK));
  }
}
