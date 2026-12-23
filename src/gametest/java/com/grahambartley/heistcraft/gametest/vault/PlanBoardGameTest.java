package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.crew.CrewPlans;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.plan.BlueprintBinding;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.board.OpenPlan;
import com.grahambartley.heistcraft.plan.board.PlanBoardBlock;
import com.grahambartley.heistcraft.plan.board.PlanBoardBlockEntity;
import com.grahambartley.heistcraft.plan.board.PlanBoards;
import com.grahambartley.heistcraft.plan.board.PlanCommit;
import com.grahambartley.heistcraft.plan.board.PlanDesk;
import com.grahambartley.heistcraft.plan.board.PlanRefusal;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import com.grahambartley.heistcraft.plan.follow.PlanRuns;
import com.grahambartley.heistcraft.plan.follow.PlanVisit;
import com.grahambartley.heistcraft.plan.follow.PlanVisitor;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.disguise.CoverBlowing;
import com.grahambartley.heistcraft.vault.disguise.CoverLedger;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;

public final class PlanBoardGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "plan-board";
  private static final String SETTING_BATCH = "plan-bonus-setting";
  private static final int LIMIT = 160;
  private static final int WAIT_TICKS = 60;
  private static final BlockPos BOARD = new BlockPos(4, 6, 1);
  private static final BlockPos ABOVE_THE_SITE = new BlockPos(4, 8, 1);
  private static final BlockPos BY_THE_DOOR = new BlockPos(4, 1, 1);
  private static final BlockPos BESIDE_THE_BUILDING = new BlockPos(8, 1, 2);
  private static final BlockPos VENT = new BlockPos(1, 1, 2);
  private static final BlockPos HATCH_ON_THE_ROOF = new BlockPos(2, 6, 2);
  private static final BlockPos VENT_ON_THE_ROOF = new BlockPos(6, 6, 2);
  private static final int HELD = 23;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final BlockPos BY_THE_BOX = new BlockPos(5, 1, 7);

  private static ConnectedTestPlayer planner(final TestContext context, final String name) {
    final ConnectedTestPlayer joined =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, ABOVE_THE_SITE);
    joined.player().setNoGravity(true);
    joined.player().setInvulnerable(true);
    return joined;
  }

  private static ItemStack casedBlueprint(final TestContext context, final VaultTestRig rig) {
    final ItemStack blueprint = new ItemStack(Blueprints.blueprint());
    blueprint.set(
        Blueprints.record(),
        BlueprintRecord.BLANK
            .boundTo(
                new BlueprintBinding(
                    DimensionKey.of(context.getWorld(), rig.site()),
                    rig.site().type(),
                    rig.site().runs()))
            .withRoom(
                new CasedRoom(
                    0,
                    "bank.hall",
                    BlockBox.create(
                        context.getAbsolutePos(VaultTestRig.WARD_MIN),
                        context.getAbsolutePos(VaultTestRig.WARD_MAX)),
                    List.of())));
    return blueprint;
  }

  private static void commitTo(
      final VaultTestRig rig, final ServerPlayerEntity leader, final Approach approach) {
    commitTo(rig, leader, approach, VaultWay.MAIN);
  }

  private static void commitTo(
      final VaultTestRig rig,
      final ServerPlayerEntity leader,
      final Approach approach,
      final VaultWay wayIn) {
    final DimensionKey site = DimensionKey.of(leader.getServerWorld(), rig.site());
    final Crews crews = Crews.of(leader.getServer());
    crews.change(
        roster ->
            roster.commit(
                leader.getUuid(), CrewPlans.of(site, rig.site().runs(), approach, wayIn)));
    final Crew crew = crews.roster().crewOf(leader.getUuid()).orElseThrow();
    PlanRuns.of(leader.getServer())
        .change(
            book ->
                crew.members()
                    .forEach(member -> book.seenOutside(site, new PlanVisitor(crew.id(), member))));
  }

  private static Optional<PlanVisit> visit(
      final VaultTestRig rig, final ServerPlayerEntity player) {
    return Crews.of(player.getServer())
        .roster()
        .crewOf(player.getUuid())
        .flatMap(
            crew ->
                PlanRuns.of(player.getServer())
                    .book()
                    .visit(
                        DimensionKey.of(player.getServerWorld(), rig.site()),
                        new PlanVisitor(crew.id(), player.getUuid())));
  }

  private static void whenSeenAtTheDoor(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final Runnable then) {
    whenSeenAt(context, rig, player, VaultWay.MAIN, then);
  }

  private static void whenSeenAt(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final VaultWay way,
      final Runnable then) {
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> visit(rig, player).flatMap(PlanVisit::entry).equals(Optional.of(way)),
        "Standing at the " + way.asString() + " marker should count as coming in by it",
        then);
  }

  private static void whenTold(
      final TestContext context,
      final ConnectedTestPlayer player,
      final String key,
      final Runnable then) {
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> player.receivedMessageKeys().contains(key),
        "The crew should be told " + key,
        then);
  }

  private static PlanChoices planFor(final Approach approach, final ServerPlayerEntity... crew) {
    return new PlanChoices(
        approach,
        VaultWay.MAIN,
        VaultWay.MAIN,
        Arrays.stream(crew)
            .collect(Collectors.toMap(ServerPlayerEntity::getUuid, member -> Role.LOOKOUT)),
        List.of());
  }

  private static void take(
      final VaultTestRig rig, final ServerPlayerEntity player, final int emeralds) {
    VaultEvents.EMERALDS_TAKEN
        .invoker()
        .onEmeraldsTaken(player.getServerWorld(), rig.site(), player, emeralds);
  }

  private static void end(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity... players) {
    CrewTestSupport.disband(context.getWorld().getServer(), players);
    rig.finish(players);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aPlanBoardIsCraftedFromPaperSticksAndAMap(final TestContext context) {
    final ItemStack paper = new ItemStack(Items.PAPER);
    final ItemStack stick = new ItemStack(Items.STICK);
    final CraftingRecipeInput input =
        CraftingRecipeInput.create(
            3,
            3,
            List.of(
                paper, stick, paper, stick, new ItemStack(Items.MAP), stick, paper, stick, paper));
    final ServerWorld world = context.getWorld();
    final ItemStack crafted =
        world
            .getRecipeManager()
            .getFirstMatch(RecipeType.CRAFTING, input, world)
            .map(recipe -> recipe.value().craft(input, world.getRegistryManager()))
            .orElse(ItemStack.EMPTY);
    context.assertTrue(crafted.isOf(PlanBoards.item()), "Expected a Plan Board, got " + crafted);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewLeaderPinsABlueprintAndCommitsOnePlanForTheStructure(final TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON)
            .with(VaultFixture.ROOF_HATCH_WAY, VaultTestRig.INSIDE);
    context.setBlockState(BOARD, PlanBoards.block());
    final ConnectedTestPlayer joined = planner(context, "plan-leader");
    final ServerPlayerEntity leader = joined.player();
    leader.setStackInHand(Hand.MAIN_HAND, casedBlueprint(context, rig));

    VaultLootSupport.use(context, leader, BOARD);

    context.assertTrue(
        leader.getMainHandStack().isEmpty(), "The Blueprint should leave the player's hand");
    context.assertTrue(
        context.getBlockState(BOARD).get(PlanBoardBlock.PLANNED), "The board should show a plan");
    final PlanBoardBlockEntity board = context.getBlockEntity(BOARD);
    final BlockPos pos = context.getAbsolutePos(BOARD);
    final PlanSheet sheet = OpenPlan.on(leader, board).right().orElseThrow().sheetFor(leader, pos);
    context.assertTrue(sheet.editable(), "The leader should be able to change the plan");
    context.assertTrue(
        sheet.ways().equals(List.of(VaultWay.MAIN, VaultWay.ROOF_HATCH)),
        "The cased room's hatch should be offered, got " + sheet.ways());

    for (final Approach approach : List.of(Approach.GHOST, Approach.LOUD)) {
      final PlanChoices choices =
          new PlanChoices(
              approach,
              VaultWay.ROOF_HATCH,
              VaultWay.MAIN,
              Map.of(leader.getUuid(), Role.MASTERMIND),
              List.of(Registries.ITEM.getId(Items.SPYGLASS)));
      context.assertTrue(
          PlanCommit.commit(leader, pos, choices).isEmpty(), "The leader's plan should be taken");
      context.assertTrue(
          OpenPlan.on(leader, board)
              .right()
              .orElseThrow()
              .sheetFor(leader, pos)
              .committed()
              .equals(Optional.of(choices)),
          "The board should show the latest plan");
    }
    final int plans =
        Crews.of(leader.getServer()).roster().crewOf(leader.getUuid()).orElseThrow().plans().size();
    context.assertTrue(plans == 1, "A crew keeps one plan for a structure, got " + plans);
    context.setBlockState(BOARD, Blocks.AIR);
    end(context, rig, leader);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFollowedPlanPaysEveryMemberFifteenPercentOfTheirTake(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer leader = planner(context, "plan-followed");
    final ConnectedTestPlayer mate = planner(context, "plan-mate");
    CrewTestSupport.crewOf(leader.player(), mate.player());
    commitTo(rig, leader.player(), Approach.GHOST);
    leader.standingAt(context, BY_THE_DOOR);
    mate.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        leader.player(),
        () ->
            whenSeenAtTheDoor(
                context,
                rig,
                mate.player(),
                () -> {
                  take(rig, leader.player(), 100);
                  take(rig, mate.player(), 20);
                  leader.standingAt(context, ABOVE_THE_SITE);
                  mate.standingAt(context, ABOVE_THE_SITE);
                  TestWaits.when(
                      context,
                      WAIT_TICKS,
                      () ->
                          VaultItems.stolenCount(leader.player()) == 15
                              && VaultItems.stolenCount(mate.player()) == 3,
                      "A followed plan should pay 15 on 100 emeralds and 3 on 20",
                      () -> end(context, rig, leader.player(), mate.player()));
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGhostPlanThatRaisesTheAlarmPaysNothing(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer joined = planner(context, "plan-broken");
    final ServerPlayerEntity player = joined.player();
    CrewTestSupport.crewOf(player);
    commitTo(rig, player, Approach.GHOST);
    joined.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        player,
        () -> {
          take(rig, player, 100);
          rig.heatTo(100);
          context.assertTrue(
              rig.site().run().band().atLeast(HeatBand.ALARM), "Full heat should be an alarm");
          TestWaits.when(
              context,
              WAIT_TICKS,
              () -> visit(rig, player).filter(PlanVisit::alarmed).isPresent(),
              "The alarm should be noted against the plan",
              () -> {
                joined.standingAt(context, ABOVE_THE_SITE);
                TestWaits.when(
                    context,
                    WAIT_TICKS,
                    () -> joined.receivedMessageKeys().contains("heistcraft.plan.broken.alarm"),
                    "The crew should hear why the plan paid nothing",
                    () -> {
                      context.assertTrue(
                          VaultItems.stolenCount(player) == 0, "A broken plan pays no bonus");
                      end(context, rig, player);
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aConPlanWithABlownCoverPaysNothing(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer joined = planner(context, "plan-con");
    final ServerPlayerEntity player = joined.player();
    CrewTestSupport.crewOf(player);
    commitTo(rig, player, Approach.CON);
    joined.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        player,
        () -> {
          take(rig, player, 100);
          CoverBlowing.blow(context.getWorld(), rig.site(), player);
          joined.standingAt(context, ABOVE_THE_SITE);
          whenTold(
              context,
              joined,
              "heistcraft.plan.broken.cover",
              () -> {
                context.assertTrue(
                    VaultItems.stolenCount(player) == 0, "A blown cover pays no bonus");
                end(context, rig, player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lookingInAtTheDoorDoesNotHideComingInByTheVent(final TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON)
            .with(VaultFixture.VENT_WAY, VENT);
    final ConnectedTestPlayer joined = planner(context, "plan-peeker");
    final ServerPlayerEntity player = joined.player();
    CrewTestSupport.crewOf(player);
    commitTo(rig, player, Approach.LOUD);
    joined.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        player,
        () -> {
          joined.standingAt(context, ABOVE_THE_SITE);
          TestWaits.when(
              context,
              WAIT_TICKS,
              () -> visit(rig, player).isEmpty(),
              "A look inside that took nothing should be forgotten",
              () -> {
                joined.standingAt(context, VENT);
                whenSeenAt(
                    context,
                    rig,
                    player,
                    VaultWay.VENT,
                    () -> {
                      take(rig, player, 100);
                      joined.standingAt(context, ABOVE_THE_SITE);
                      whenTold(
                          context,
                          joined,
                          "heistcraft.plan.broken.way",
                          () -> end(context, rig, player));
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT, skyAccess = true)
  public void aWayPassedUnderOpenSkyGivesWayToTheNext(final TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON)
            .with(VaultFixture.ROOF_HATCH_WAY, HATCH_ON_THE_ROOF)
            .with(VaultFixture.VENT_WAY, VENT_ON_THE_ROOF);
    final ConnectedTestPlayer joined = planner(context, "plan-skywalker");
    final ServerPlayerEntity player = joined.player();
    CrewTestSupport.crewOf(player);
    commitTo(rig, player, Approach.LOUD, VaultWay.VENT);
    joined.standingAt(context, HATCH_ON_THE_ROOF);
    whenSeenAt(
        context,
        rig,
        player,
        VaultWay.ROOF_HATCH,
        () -> {
          joined.standingAt(context, VENT_ON_THE_ROOF);
          whenSeenAt(
              context,
              rig,
              player,
              VaultWay.VENT,
              () -> {
                take(rig, player, 100);
                joined.standingAt(context, ABOVE_THE_SITE);
                whenTold(
                    context,
                    joined,
                    "heistcraft.plan.bonus",
                    () -> {
                      context.assertTrue(
                          VaultItems.stolenCount(player) == 15, "The vent plan should pay 15");
                      end(context, rig, player);
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void joiningACrewFromInsideCountsAsNoWayIn(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer leader = planner(context, "plan-host");
    final ConnectedTestPlayer late = planner(context, "plan-late");
    CrewTestSupport.crewOf(leader.player());
    commitTo(rig, leader.player(), Approach.LOUD);
    late.standingAt(context, BY_THE_DOOR);
    CrewTestSupport.join(leader.player(), late.player());
    leader.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        leader.player(),
        () -> {
          take(rig, leader.player(), 100);
          take(rig, late.player(), 100);
          leader.standingAt(context, ABOVE_THE_SITE);
          late.standingAt(context, ABOVE_THE_SITE);
          whenTold(
              context,
              leader,
              "heistcraft.plan.broken.way",
              () -> end(context, rig, leader.player(), late.player()));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aMemberWaitingBesideTheBuildingIsNamedAndTheBonusWaits(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer leader = planner(context, "plan-first");
    final ConnectedTestPlayer mate = planner(context, "plan-waiting");
    CrewTestSupport.crewOf(leader.player(), mate.player());
    commitTo(rig, leader.player(), Approach.LOUD);
    mate.standingAt(context, BESIDE_THE_BUILDING);
    leader.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        leader.player(),
        () -> {
          take(rig, leader.player(), 100);
          leader.standingAt(context, ABOVE_THE_SITE);
          whenTold(
              context,
              leader,
              "heistcraft.plan.missing",
              () -> {
                context.assertTrue(
                    visit(rig, mate.player()).filter(PlanVisit::beenIn).isEmpty(),
                    "Waiting beside the building is not going in");
                mate.standingAt(context, BY_THE_DOOR);
                whenSeenAtTheDoor(
                    context,
                    rig,
                    mate.player(),
                    () -> {
                      take(rig, mate.player(), 20);
                      mate.standingAt(context, ABOVE_THE_SITE);
                      whenTold(
                          context,
                          leader,
                          "heistcraft.plan.bonus",
                          () -> end(context, rig, leader.player(), mate.player()));
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDeathLosesTheTakeAndARearmDropsThePlan(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer joined = planner(context, "plan-keeps");
    final ConnectedTestPlayer other = planner(context, "plan-dies");
    final ServerPlayerEntity keeps = joined.player();
    final ServerPlayerEntity dies = other.player();
    CrewTestSupport.crewOf(keeps, dies);
    commitTo(rig, keeps, Approach.LOUD);
    joined.standingAt(context, BY_THE_DOOR);
    other.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        keeps,
        () ->
            whenSeenAtTheDoor(
                context,
                rig,
                dies,
                () -> {
                  take(rig, keeps, 100);
                  take(rig, dies, 100);
                  final GameRules.BooleanRule keepInventory =
                      context.getWorld().getGameRules().get(GameRules.KEEP_INVENTORY);
                  keepInventory.set(true, context.getWorld().getServer());
                  keeps.kill();
                  keepInventory.set(false, context.getWorld().getServer());
                  dies.kill();
                  context.assertTrue(
                      visit(rig, keeps).orElseThrow().emeralds() == 100,
                      "A death that keeps the inventory should keep the take");
                  context.assertTrue(
                      visit(rig, dies).orElseThrow().emeralds() == 0,
                      "A death should lose the take");

                  VaultEvents.ARMED.invoker().onSiteChanged(context.getWorld(), rig.site());
                  context.assertTrue(
                      visit(rig, keeps).isEmpty()
                          && Crews.of(keeps.getServer())
                              .roster()
                              .crewOf(keeps.getUuid())
                              .orElseThrow()
                              .plans()
                              .isEmpty(),
                      "A vault that arms again should drop its plan and visits");
                  end(context, rig, keeps, dies);
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theGetawayCountsAndABonusWaitsForAMemberWhoLoggedOut(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer leader = planner(context, "plan-getaway");
    final ConnectedTestPlayer mate = planner(context, "plan-offline");
    final ServerPlayerEntity player = leader.player();
    CrewTestSupport.crewOf(player, mate.player());
    commitTo(rig, player, Approach.LOUD);
    leader.standingAt(context, BY_THE_DOOR);
    mate.standingAt(context, BY_THE_DOOR);
    VaultSites.of(context.getWorld())
        .updateRun(rig.site().key(), run -> run.withGetawayOwed(player.getUuid()));
    TestWaits.when(
        context,
        WAIT_TICKS,
        () ->
            VaultOccupants.siteOf(player).isPresent()
                && visit(rig, mate.player()).flatMap(PlanVisit::entry).isPresent(),
        "Both members should be inside",
        () -> {
          take(rig, mate.player(), 100);
          mate.standingAt(context, ABOVE_THE_SITE);
          TestWaits.when(
              context,
              WAIT_TICKS,
              () -> visit(rig, mate.player()).filter(PlanVisit::inside).isEmpty(),
              "The mate should be out",
              () -> {
                ConnectedTestPlayer.leaveWithoutFinishing(context, mate.player());
                leader.standingAt(context, ABOVE_THE_SITE);
                whenTold(
                    context,
                    leader,
                    "heistcraft.plan.bonus",
                    () -> {
                      final int[] owed = new int[1];
                      PlanRuns.of(player.getServer())
                          .change(book -> owed[0] = book.collect(mate.player().getUuid()));
                      context.assertTrue(
                          owed[0] == 15, "The mate should be owed 15, got " + owed[0]);
                      end(context, rig, player, mate.player());
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyTheLeaderCommitsAndOnlyWhileTheCrewIsOut(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    context.setBlockState(BOARD, PlanBoards.block());
    final ConnectedTestPlayer lead = planner(context, "plan-chief");
    final ConnectedTestPlayer other = planner(context, "plan-member");
    final ServerPlayerEntity leader = lead.player();
    final ServerPlayerEntity member = other.player();
    CrewTestSupport.crewOf(leader, member);
    leader.setStackInHand(Hand.MAIN_HAND, casedBlueprint(context, rig));
    VaultLootSupport.use(context, leader, BOARD);
    final BlockPos pos = context.getAbsolutePos(BOARD);
    final PlanChoices con = planFor(Approach.CON, leader, member);

    context.assertTrue(
        PlanCommit.commit(member, pos, con).equals(Optional.of(PlanRefusal.NOT_LEADER)),
        "A member should not be able to commit");
    CoverLedger.of(context.getWorld()).burn(rig.site().key(), member.getUuid());
    context.assertTrue(
        PlanCommit.commit(leader, pos, con).equals(Optional.of(PlanRefusal.COVER_BLOWN)),
        "A Con cannot be planned where a member is already known");
    context.assertTrue(
        PlanCommit.commit(leader, pos, planFor(Approach.LOUD, leader, member)).isEmpty(),
        "Another approach should still be taken");
    other.standingAt(context, BY_THE_DOOR);
    context.assertTrue(
        PlanCommit.commit(leader, pos, planFor(Approach.LOUD, leader, member))
            .equals(Optional.of(PlanRefusal.CREW_INSIDE)),
        "The plan should be fixed while a member is inside");
    VaultSites.of(context.getWorld()).updateRun(rig.site().key(), VaultRun::asRetired);
    context.assertTrue(
        PlanCommit.commit(leader, pos, planFor(Approach.LOUD, leader, member))
            .equals(Optional.of(PlanRefusal.VAULT_RETIRED)),
        "A retired vault has nothing left to plan");
    context.setBlockState(BOARD, Blocks.AIR);
    end(context, rig, leader, member);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBoardStaysWithItsCrewAndGivesThePinnerTheBlueprintBack(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    context.setBlockState(BOARD, PlanBoards.block());
    final ServerPlayerEntity pinner = planner(context, "plan-pinner").player();
    final ServerPlayerEntity member = planner(context, "plan-stays").player();
    CrewTestSupport.crewOf(pinner, member);
    pinner.setStackInHand(Hand.OFF_HAND, casedBlueprint(context, rig));
    VaultLootSupport.use(context, pinner, BOARD);
    context.assertTrue(
        pinner.getOffHandStack().isEmpty(), "A Blueprint in the off hand should be pinned too");
    final PlanBoardBlockEntity board = context.getBlockEntity(BOARD);
    Crews.of(pinner.getServer()).change(roster -> roster.leave(pinner.getUuid()));

    context.assertTrue(
        PlanCommit.commit(member, context.getAbsolutePos(BOARD), planFor(Approach.LOUD, member))
            .isEmpty(),
        "The board should stay with the crew it was pinned for");
    PlanDesk.takeBack(pinner, board);
    context.assertTrue(
        pinner.getInventory().count(Blueprints.blueprint()) == 1,
        "Whoever pinned the Blueprint should get it back");
    context.assertFalse(
        context.getBlockState(BOARD).get(PlanBoardBlock.PLANNED), "The board should be empty");
    context.setBlockState(BOARD, Blocks.AIR);
    end(context, rig, pinner, member);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void emeraldsTakenFromABoxCountTowardsTheTake(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final DepositBoxBlockEntity box = VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ConnectedTestPlayer joined = planner(context, "plan-looter");
    final ServerPlayerEntity player = joined.player();
    box.hold(
        player.getUuid(),
        List.of(new ItemStack(Items.EMERALD, HELD), new ItemStack(Items.DIAMOND, 2)));
    CrewTestSupport.crewOf(player);
    commitTo(rig, player, Approach.LOUD);
    joined.standingAt(context, BY_THE_BOX);
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> visit(rig, player).isPresent(),
        "Being inside should start a visit",
        () -> {
          VaultLootSupport.use(context, player, BOX);
          VaultLootSupport.takeEverything(player);
          player.closeHandledScreen();
          final int counted = visit(rig, player).orElseThrow().emeralds();
          context.assertTrue(counted == HELD, "Took " + HELD + " emeralds but counted " + counted);
          end(context, rig, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = SETTING_BATCH, tickLimit = LIMIT)
  public void theBonusFollowsItsSetting(final TestContext context) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ConnectedTestPlayer joined = planner(context, "plan-setting");
    final ServerPlayerEntity player = joined.player();
    CrewTestSupport.crewOf(player);
    commitTo(rig, player, Approach.LOUD);
    joined.standingAt(context, BY_THE_DOOR);
    whenSeenAtTheDoor(
        context,
        rig,
        player,
        () -> {
          service.update(original.withHeists(original.heists().withPlanBonus(40)));
          take(rig, player, 100);
          joined.standingAt(context, ABOVE_THE_SITE);
          TestWaits.when(
              context,
              WAIT_TICKS,
              () -> VaultItems.stolenCount(player) > 0,
              "A followed plan should pay",
              () -> {
                service.update(original);
                context.assertTrue(
                    VaultItems.stolenCount(player) == 40, "40% of 100 emeralds should be 40");
                end(context, rig, player);
              });
        });
  }
}
