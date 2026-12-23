package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.CrewPlan;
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
import com.grahambartley.heistcraft.plan.board.PlanBoardBlock;
import com.grahambartley.heistcraft.plan.board.PlanBoardBlockEntity;
import com.grahambartley.heistcraft.plan.board.PlanBoards;
import com.grahambartley.heistcraft.plan.board.PlanDesk;
import com.grahambartley.heistcraft.plan.board.PlanSheet;
import com.grahambartley.heistcraft.plan.follow.PlanRuns;
import com.grahambartley.heistcraft.plan.follow.PlanVisit;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

public final class PlanBoardGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "plan-board";
  private static final String SETTING_BATCH = "plan-bonus-setting";
  private static final int LIMIT = 160;
  private static final int WAIT_TICKS = 60;
  private static final BlockPos BOARD = new BlockPos(4, 6, 1);
  private static final BlockPos ABOVE_THE_SITE = new BlockPos(4, 8, 1);
  private static final BlockPos BY_THE_DOOR = new BlockPos(4, 1, 1);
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
    final CrewPlan plan =
        CrewPlans.of(
            DimensionKey.of(leader.getServerWorld(), rig.site()),
            rig.site().runs(),
            approach,
            VaultWay.MAIN);
    Crews.of(leader.getServer()).change(roster -> roster.commit(leader.getUuid(), plan));
  }

  private static Optional<PlanVisit> visit(
      final VaultTestRig rig, final ServerPlayerEntity player) {
    return PlanRuns.of(player.getServer())
        .book()
        .visit(DimensionKey.of(player.getServerWorld(), rig.site()), player.getUuid());
  }

  private static void whenSeenAtTheDoor(
      final TestContext context,
      final VaultTestRig rig,
      final ServerPlayerEntity player,
      final Runnable then) {
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> visit(rig, player).flatMap(PlanVisit::wayIn).equals(Optional.of(VaultWay.MAIN)),
        "Standing in the main door should count as coming in by it",
        then);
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
    final PlanSheet sheet = PlanDesk.sheetFor(leader, board);
    context.assertTrue(sheet.editable(), "The leader should be able to change the plan");
    context.assertTrue(
        sheet.ways().equals(List.of(VaultWay.MAIN, VaultWay.ROOF_HATCH)),
        "The cased room's hatch should be offered, got " + sheet.ways());

    final BlockPos pos = context.getAbsolutePos(BOARD);
    for (final Approach approach : List.of(Approach.GHOST, Approach.LOUD)) {
      final PlanChoices choices =
          new PlanChoices(
              approach,
              VaultWay.ROOF_HATCH,
              VaultWay.MAIN,
              Map.of(leader.getUuid(), Role.MASTERMIND),
              List.of(Registries.ITEM.getId(Items.SPYGLASS)));
      context.assertTrue(
          PlanDesk.commit(leader, pos, choices).isEmpty(), "The leader's plan should be taken");
      context.assertTrue(
          PlanDesk.sheetFor(leader, board).committed().equals(Optional.of(choices)),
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
  public void emeraldsTakenFromABoxCountTowardsTheTake(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    VaultLootSupport.place(context, BOX, DepositBoxKind.TOP);
    final ConnectedTestPlayer joined = planner(context, "plan-looter");
    final ServerPlayerEntity player = joined.player();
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
          final int carried = player.getInventory().count(Items.EMERALD);
          final int counted = visit(rig, player).orElseThrow().emeralds();
          context.assertTrue(carried > 0, "The top box should hold emeralds");
          context.assertTrue(
              counted == carried, "Took " + carried + " emeralds but counted " + counted);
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
