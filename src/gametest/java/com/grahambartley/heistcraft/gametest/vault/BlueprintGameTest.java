package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.explosive.ExplosiveCloud;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.crew.CrewTestSupport;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.plan.BlueprintBinding;
import com.grahambartley.heistcraft.plan.BlueprintItem;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.Blueprints;
import com.grahambartley.heistcraft.plan.CasedRoom;
import com.grahambartley.heistcraft.plan.GuardMarking;
import com.grahambartley.heistcraft.plan.GuardRoute;
import com.grahambartley.heistcraft.plan.MarkDwell;
import com.grahambartley.heistcraft.plan.RoomMark;
import com.grahambartley.heistcraft.plan.RoomMarkKind;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultRoom;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BlueprintGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "blueprint";
  private static final BlockPos ROOM_MIN = new BlockPos(0, 1, 4);
  private static final BlockPos ROOM_MAX = new BlockPos(8, 4, 8);
  private static final BlockPos TRIPWIRE = new BlockPos(6, 1, 8);
  private static final BlockPos WATCHER = new BlockPos(1, 1, 6);
  private static final BlockPos TRAPDOOR = new BlockPos(3, 1, 8);
  private static final BlockPos GUARD_POST = new BlockPos(6, 1, 7);
  private static final BlockPos WINDOW_ROOM_MIN = new BlockPos(0, 1, 5);
  private static final BlockPos WINDOW_ROOM_MAX = new BlockPos(4, 4, 8);
  private static final BlockPos WINDOW = new BlockPos(2, 2, 4);
  private static final BlockPos PEEPER = new BlockPos(2, 1, 2);
  private static final int CASE_TICKS = 40;
  private static final int WAIT_TICKS = 120;
  private static final int SWAP_TICK = 30;
  private static final int OUT_OF_DATE_TICKS = 3;

  private static ServerPlayerEntity standingStill(
      final TestContext context, final String name, final BlockPos at) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    player.setNoGravity(true);
    player.setInvulnerable(true);
    return player;
  }

  private static BlueprintRecord recordIn(final ServerPlayerEntity player, final Hand hand) {
    return BlueprintItem.recordOf(player.getStackInHand(hand));
  }

  private static void withHall(final TestContext context, final VaultTestRig rig) {
    VaultSites.of(context.getWorld())
        .update(
            rig.site().key(),
            site ->
                site.withRooms(
                    List.of(
                        new VaultRoom(
                            "bank.hall",
                            BlockBox.create(
                                context.getAbsolutePos(ROOM_MIN),
                                context.getAbsolutePos(ROOM_MAX))))));
  }

  private static ItemStack boundTo(final ServerWorld world, final VaultSite site) {
    final ItemStack blueprint = new ItemStack(Blueprints.blueprint());
    blueprint.set(
        Blueprints.record(),
        BlueprintRecord.BLANK.boundTo(
            new BlueprintBinding(DimensionKey.of(world, site), site.type(), site.runs())));
    return blueprint;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH)
  public void aBlueprintIsCraftedFromAMapAFeatherAndAnInkSac(final TestContext context) {
    final List<ItemStack> stacks =
        new ArrayList<>(
            List.of(
                new ItemStack(Items.MAP),
                new ItemStack(Items.FEATHER),
                new ItemStack(Items.INK_SAC),
                ItemStack.EMPTY));
    final CraftingRecipeInput input = CraftingRecipeInput.create(2, 2, stacks);
    final ServerWorld world = context.getWorld();
    final ItemStack crafted =
        world
            .getRecipeManager()
            .getFirstMatch(RecipeType.CRAFTING, input, world)
            .map(recipe -> recipe.value().craft(input, world.getRegistryManager()))
            .orElse(ItemStack.EMPTY);
    context.assertTrue(
        crafted.isOf(Blueprints.blueprint()), "Expected a Blueprint, got " + crafted);
    context.assertFalse(
        BlueprintItem.recordOf(crafted).isBound(), "A new Blueprint should start unbound");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS)
  public void aBlueprintBindsToTheVaultItIsCarriedInto(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerPlayerEntity player = standingStill(context, "blueprint-binder", WATCHER);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Blueprints.blueprint()));
    TestWaits.when(
        context,
        WAIT_TICKS - 10,
        () -> recordIn(player, Hand.MAIN_HAND).isBound(),
        "The Blueprint should bind once carried into the vault",
        () -> {
          final BlueprintBinding binding = recordIn(player, Hand.MAIN_HAND).binding().orElseThrow();
          context.assertTrue(
              binding.site().equals(DimensionKey.of(context.getWorld(), rig.site())),
              "The Blueprint should bind to the vault it entered, got " + binding);
          context.assertTrue(
              binding.type().equals(VaultTypes.BANK), "The binding should name the bank");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS)
  public void aBlueprintStaysUnboundOutsideTheWard(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerPlayerEntity player =
        standingStill(context, "blueprint-outsider", VaultTestRig.OUTSIDE);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Blueprints.blueprint()));
    context.runAtTick(
        WAIT_TICKS - 20,
        () -> {
          context.assertTrue(
              rig.site().contains(player.getBlockPos()),
              "The player should stand inside the vault's bounds");
          context.assertFalse(
              recordIn(player, Hand.MAIN_HAND).isBound(),
              "The Blueprint should not bind outside the ward");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS + 40)
  public void casingARoomThroughGlassPanesFromOutsideTheWardAddsNoHeat(final TestContext context) {
    casesThroughAWindow(context, Blocks.GLASS_PANE, "blueprint-pane");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS + 40)
  public void casingARoomThroughIronBarsFromOutsideTheWardAddsNoHeat(final TestContext context) {
    casesThroughAWindow(context, Blocks.IRON_BARS, "blueprint-bars");
  }

  private static void casesThroughAWindow(
      final TestContext context, final Block window, final String name) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    VaultSites.of(world)
        .update(
            rig.site().key(),
            site ->
                site.withRooms(
                    List.of(
                        new VaultRoom(
                            "bank.hall",
                            BlockBox.create(
                                context.getAbsolutePos(WINDOW_ROOM_MIN),
                                context.getAbsolutePos(WINDOW_ROOM_MAX))))));
    context.setBlockState(WINDOW, window);
    context.setBlockState(WINDOW.up(), window);
    final ServerPlayerEntity player = standingStill(context, name, PEEPER);
    context.assertFalse(
        rig.site().warded(player.getBlockPos()), "The player should stand outside the ward");
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        Vec3d.ofCenter(context.getAbsolutePos(new BlockPos(2, 3, 7))));
    player.setStackInHand(Hand.MAIN_HAND, boundTo(world, rig.site()));
    final int heatBefore = rig.site().run().heat();
    TestWaits.when(
        context,
        WAIT_TICKS,
        () -> !recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
        "The room should be cased through the window",
        () -> {
          context.assertTrue(
              rig.site().run().heat() == heatBefore,
              "Casing from outside the ward should add no heat");
          context.assertTrue(
              rig.site().run().clocks().isEmpty(), "Casing should not start the heist clock");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS + 40)
  public void lookingAtARoomForTwoSecondsCasesItsLockedDoorsAndTripwiresButNotItsTrapdoors(
      final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    withHall(context, rig);
    context.setBlockState(TRIPWIRE, Blocks.TRIPWIRE);
    context.setBlockState(TRAPDOOR, Blocks.IRON_TRAPDOOR);
    final ServerPlayerEntity player = standingStill(context, "blueprint-caser", WATCHER);
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        Vec3d.ofCenter(context.getAbsolutePos(new BlockPos(5, 2, 7))));
    player.setStackInHand(Hand.MAIN_HAND, boundTo(world, rig.site()));
    final int heatBefore = rig.site().run().heat();
    context.runAtTick(
        CASE_TICKS - 10,
        () -> {
          context.assertTrue(
              recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
              "A room should take two seconds to case");
          TestWaits.when(
              context,
              WAIT_TICKS - CASE_TICKS + 10,
              () -> !recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
              "The room should be cased after two seconds in sight",
              () -> {
                final CasedRoom room = recordIn(player, Hand.MAIN_HAND).rooms().getFirst();
                context.assertTrue(
                    room.name().equals("bank.hall"), "Cased the wrong room: " + room);
                context.assertTrue(
                    room.marks(RoomMarkKind.TRIPWIRE).stream()
                        .map(RoomMark::pos)
                        .anyMatch(context.getAbsolutePos(TRIPWIRE)::equals),
                    "The tripwire should be on the plan, got " + room.marks());
                context.assertTrue(
                    room.marks(RoomMarkKind.DOOR).stream()
                        .anyMatch(door -> door.metal().equals(Optional.of(LockMetal.IRON))),
                    "The sealed door should be on the plan with its iron lock, got "
                        + room.marks());
                context.assertFalse(
                    room.marks(RoomMarkKind.DOOR).stream()
                        .map(RoomMark::pos)
                        .anyMatch(context.getAbsolutePos(TRAPDOOR)::equals),
                    "An unlocked trapdoor should not be on the plan, got " + room.marks());
                context.assertTrue(
                    rig.site().run().heat() == heatBefore, "Casing a room should add no heat");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS + 40)
  public void swappingToAnotherBlueprintStartsTheCasingAgain(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    withHall(context, rig);
    final ServerPlayerEntity player = standingStill(context, "blueprint-swapper", WATCHER);
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        Vec3d.ofCenter(context.getAbsolutePos(new BlockPos(5, 2, 7))));
    player.setStackInHand(Hand.MAIN_HAND, boundTo(world, rig.site()));
    context.runAtTick(
        SWAP_TICK, () -> player.setStackInHand(Hand.MAIN_HAND, boundTo(world, rig.site())));
    context.runAtTick(
        SWAP_TICK + CASE_TICKS - 10,
        () -> {
          context.assertTrue(
              recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
              "The second Blueprint should not keep the first one's casing time");
          TestWaits.when(
              context,
              WAIT_TICKS - CASE_TICKS + 10,
              () -> !recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
              "The second Blueprint should case the room after two seconds of its own",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS)
  public void aReArmedVaultPutsTheBlueprintOutOfDateUntilItIsUsedAgain(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity player =
        standingStill(context, "blueprint-rearm", VaultTestRig.OUTSIDE);
    final ItemStack blueprint = boundTo(world, rig.site());
    player.setStackInHand(Hand.MAIN_HAND, blueprint);
    VaultSites.of(world).update(rig.site().key(), VaultSite::rearmed);
    TestWaits.when(
        context,
        OUT_OF_DATE_TICKS,
        () -> recordIn(player, Hand.MAIN_HAND).outOfDate(),
        "The Blueprint should go out of date once its vault re-arms",
        () -> {
          player.getStackInHand(Hand.MAIN_HAND).use(world, player, Hand.MAIN_HAND);
          final BlueprintRecord restarted = recordIn(player, Hand.MAIN_HAND);
          context.assertFalse(restarted.outOfDate(), "Using it should start a new casing");
          context.assertTrue(
              restarted.binding().orElseThrow().run() == rig.site().runs(),
              "The new casing should follow the vault's current run");
          context.assertTrue(restarted.rooms().isEmpty(), "A new casing should start empty");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS)
  public void aGuardWatchedThroughASpyglassIsMarkedForTheWholeCrew(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final TurnkeyEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, GUARD_POST);
    guard.setAiDisabled(true);
    final ServerPlayerEntity marker = standingStill(context, "blueprint-marker", WATCHER);
    final ServerPlayerEntity mate = standingStill(context, "blueprint-mate", VaultTestRig.OUTSIDE);
    final ServerPlayerEntity stranger =
        standingStill(context, "blueprint-stranger", VaultTestRig.OUTSIDE);
    CrewTestSupport.crewOf(marker, mate);
    marker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.SPYGLASS));
    marker.setStackInHand(Hand.OFF_HAND, boundTo(world, rig.site()));
    marker.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, guard.getEyePos());
    marker.setCurrentHand(Hand.MAIN_HAND);
    TestWaits.when(
        context,
        WAIT_TICKS - 10,
        () -> GuardMarking.seenBy(mate).contains(guard.getId()),
        "The marked guard should show for the marker's crew mate",
        () -> {
          context.assertTrue(
              GuardMarking.seenBy(marker).contains(guard.getId()),
              "The marker should see his own mark");
          context.assertFalse(
              GuardMarking.seenBy(stranger).contains(guard.getId()),
              "A player outside the crew should not see the mark");
          final List<GuardRoute> routes = recordIn(marker, Hand.OFF_HAND).routes();
          context.assertTrue(
              routes.stream().anyMatch(route -> route.guard().equals(guard.getUuid())),
              "The guard's route should be drawn on the Blueprint, got " + routes);
          CrewTestSupport.disband(world.getServer(), marker, mate);
          rig.finish(marker, mate, stranger);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS + 40)
  public void aGuardInSmokeIsNotMarkedUntilTheSmokeClears(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    final TurnkeyEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, GUARD_POST);
    guard.setAiDisabled(true);
    final ServerPlayerEntity marker = standingStill(context, "blueprint-smoked", WATCHER);
    marker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.SPYGLASS));
    marker.setStackInHand(Hand.OFF_HAND, boundTo(world, rig.site()));
    marker.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, guard.getEyePos());
    marker.setCurrentHand(Hand.MAIN_HAND);
    final ExplosiveCloud smoke =
        ExplosiveClouds.open(world, ExplosiveCloud.Kind.SMOKE, guard.getEyePos(), null);
    context.waitAndRun(
        MarkDwell.MARK_TICKS + 20,
        () -> {
          context.assertFalse(
              GuardMarking.seenBy(marker).contains(guard.getId()),
              "A guard inside smoke should not be marked");
          ExplosiveClouds.close(world, smoke);
          TestWaits.when(
              context,
              MarkDwell.MARK_TICKS + 20,
              () -> GuardMarking.seenBy(marker).contains(guard.getId()),
              "The guard should be marked once the smoke clears",
              () -> rig.finish(marker));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WAIT_TICKS + 80)
  public void aRoomBehindSmokeIsNotCasedUntilTheSmokeClears(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.BANK, LockMetal.IRON);
    final ServerWorld world = context.getWorld();
    withHall(context, rig);
    final ServerPlayerEntity player = standingStill(context, "blueprint-smoke-caser", WATCHER);
    final Vec3d focus = Vec3d.ofCenter(context.getAbsolutePos(new BlockPos(5, 2, 7)));
    player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, focus);
    player.setStackInHand(Hand.MAIN_HAND, boundTo(world, rig.site()));
    final ExplosiveCloud smoke =
        ExplosiveClouds.open(
            world, ExplosiveCloud.Kind.SMOKE, player.getEyePos().add(focus).multiply(0.5), null);
    context.waitAndRun(
        CASE_TICKS + 20,
        () -> {
          context.assertTrue(
              recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
              "A room behind smoke should not be cased");
          ExplosiveClouds.close(world, smoke);
          TestWaits.when(
              context,
              CASE_TICKS + 20,
              () -> !recordIn(player, Hand.MAIN_HAND).rooms().isEmpty(),
              "The room should be cased once the smoke clears",
              () -> rig.finish(player));
        });
  }
}
