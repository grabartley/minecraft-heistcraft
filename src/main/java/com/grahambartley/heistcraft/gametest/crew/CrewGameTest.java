package com.grahambartley.heistcraft.gametest.crew;

import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewMate;
import com.grahambartley.heistcraft.crew.CrewOutcome;
import com.grahambartley.heistcraft.crew.CrewState;
import com.grahambartley.heistcraft.crew.CrewSync;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.gametest.lock.MinigameTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import com.grahambartley.heistcraft.lock.pick.PuzzleDifficulty;
import com.grahambartley.heistcraft.network.CrewSyncPayload;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.heat.VaultTicker;
import com.grahambartley.heistcraft.vault.kit.DrillRules;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlockEntity;
import com.grahambartley.heistcraft.vault.kit.ThermalDrilling;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

public final class CrewGameTest implements FabricGameTest {

  private static final String BATCH = "crews";
  private static final String NOTICE = "heistcraft.crew.";
  private static final int LIMIT = 80;
  private static final int OCCUPIED_TICK = 25;
  private static final int SITE_KEY_BASE = 4_000_000;
  private static final int SITE_KEY_SPREAD = 1_000_000;
  private static final BlockPos MUSCLE_POST = new BlockPos(8, 7, 8);
  private static final BlockPos FAR = new BlockPos(4, 1, -12);
  private static final PuzzleDifficulty DIAMOND_MATCHED = new PuzzleDifficulty(2, 6, 14);
  private static final PuzzleDifficulty DIAMOND_FOR_A_LOCKSMITH = new PuzzleDifficulty(3, 6, 19);
  private static final BlockPos INSIDE_A = new BlockPos(1, 1, 1);
  private static final BlockPos INSIDE_B = new BlockPos(5, 1, 5);

  @BeforeBatch(batchId = BATCH)
  public void openTheMinigame(ServerWorld world) {
    MinigameTestSupport.picking(true);
  }

  @AfterBatch(batchId = BATCH)
  public void putTheConfigBack(ServerWorld world) {
    MinigameTestSupport.restore();
  }

  private static int run(final ServerPlayerEntity player, final String command) {
    try {
      return player
          .getServer()
          .getCommandManager()
          .getDispatcher()
          .execute(command, player.getCommandSource());
    } catch (final CommandSyntaxException refused) {
      throw new IllegalStateException("/" + command + " was refused: " + refused.getMessage());
    }
  }

  private static ServerPlayerEntity standingStill(
      final TestContext context, final String name, final BlockPos at) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    player.setNoGravity(true);
    player.setInvulnerable(true);
    return player;
  }

  private static CrewState stateOf(
      final MinecraftServer server,
      final ServerPlayerEntity viewer,
      final ServerPlayerEntity mate) {
    final Crew crew = Crews.of(server).roster().crewOf(viewer.getUuid()).orElseThrow();
    return CrewViews.matesOf(server, crew, viewer).stream()
        .filter(view -> view.id().equals(mate.getUuid()))
        .findFirst()
        .orElseThrow()
        .state();
  }

  private static void crewOf(final ServerPlayerEntity leader, final ServerPlayerEntity... members) {
    final Crews crews = Crews.of(leader.getServer());
    crews.change(roster -> roster.create(leader.getUuid()));
    for (final ServerPlayerEntity member : members) {
      crews.change(roster -> roster.invite(leader.getUuid(), member.getUuid(), members.length + 1));
      crews.change(roster -> roster.join(member.getUuid(), leader.getUuid(), members.length + 1));
    }
  }

  private static void disband(final MinecraftServer server, final ServerPlayerEntity... players) {
    for (final ServerPlayerEntity player : players) {
      Crews.of(server).change(roster -> roster.leave(player.getUuid()));
    }
  }

  private static void planRole(
      final ServerPlayerEntity player, final DimensionKey site, final Role role) {
    final Crews crews = Crews.of(player.getServer());
    crews.change(roster -> roster.create(player.getUuid()));
    final CrewOutcome committed =
        crews.change(
            roster -> roster.commit(player.getUuid(), site, Map.of(player.getUuid(), role)));
    if (committed != CrewOutcome.COMMITTED) {
      throw new IllegalStateException("The plan was not committed: " + committed);
    }
  }

  private static void assertPicksAt(
      final TestContext context,
      final ServerPlayerEntity player,
      final VaultSite site,
      final PuzzleDifficulty expected,
      final String message) {
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.masterPick()));
    context.runAtTick(OCCUPIED_TICK, () -> MinigameTestSupport.use(context, player));
    context.runAtTick(
        OCCUPIED_TICK + 1,
        () -> {
          context.assertTrue(
              expected.equals(MinigameTestSupport.attemptOf(player).puzzle().difficulty()),
              message);
          disband(context.getWorld().getServer(), player);
          VaultSites.of(context.getWorld()).remove(site.key());
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static VaultSite siteOverTheTest(final TestContext context) {
    final BlockBox bounds =
        BlockBox.create(
            context.getAbsolutePos(BlockPos.ORIGIN), context.getAbsolutePos(new BlockPos(6, 5, 6)));
    final int unique = ThreadLocalRandom.current().nextInt(SITE_KEY_SPREAD);
    final VaultSite site =
        VaultSite.fresh(
            new ChunkPos(SITE_KEY_BASE + unique, SITE_KEY_BASE),
            VaultTypes.WAYSTATION,
            bounds,
            List.of(),
            context.getAbsolutePos(BlockPos.ORIGIN));
    VaultSites.of(context.getWorld()).put(site);
    return site;
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void inviteAndJoinCommandsFormACrew(TestContext context) {
    final ConnectedTestPlayer leader = ConnectedTestPlayer.join(context, "crew-leader");
    final ConnectedTestPlayer friend = ConnectedTestPlayer.join(context, "crew-friend");

    run(leader.player(), "heistcraft crew create");
    run(leader.player(), "heistcraft crew invite crew-friend");
    run(friend.player(), "heistcraft crew join crew-leader");

    final Optional<Crew> crew =
        Crews.of(context.getWorld().getServer()).roster().crewOf(friend.player().getUuid());
    context.assertTrue(crew.isPresent(), "Joining should put the friend in a crew");
    context.assertTrue(
        crew.get().members().equals(List.of(leader.player().getUuid(), friend.player().getUuid())),
        "The friend should join the leader's crew behind the leader, got " + crew.get().members());
    context.assertTrue(
        friend.receivedMessageKeys().contains(NOTICE + "invite"),
        "The friend should be told about the invite");
    context.assertTrue(
        leader.receivedMessageKeys().contains(NOTICE + "joined"),
        "The leader should be told the friend joined");
    context.assertFalse(
        friend.receivedMessageKeys().contains(NOTICE + "joined"),
        "The friend should not be told about their own join");
    disband(context.getWorld().getServer(), leader.player(), friend.player());
    ConnectedTestPlayer.leaveWithoutFinishing(context, friend.player());
    ConnectedTestPlayer.finish(context, leader.player());
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void aKickedPlayerIsToldAndTheCrewSeesThemGo(TestContext context) {
    final ConnectedTestPlayer leader = ConnectedTestPlayer.join(context, "kick-leader");
    final ConnectedTestPlayer stays = ConnectedTestPlayer.join(context, "kick-stays");
    final ConnectedTestPlayer kicked = ConnectedTestPlayer.join(context, "kick-kicked");
    crewOf(leader.player(), stays.player(), kicked.player());
    stays.forgetReceived();
    kicked.forgetReceived();

    run(leader.player(), "heistcraft crew kick kick-kicked");

    context.assertTrue(
        kicked.receivedMessageKeys().contains(NOTICE + "you_were_kicked"),
        "The kicked player should be told they were kicked");
    context.assertTrue(
        stays.receivedMessageKeys().contains(NOTICE + "kicked"),
        "The rest of the crew should see the kick");
    disband(context.getWorld().getServer(), leader.player(), stays.player());
    ConnectedTestPlayer.leaveWithoutFinishing(context, kicked.player());
    ConnectedTestPlayer.leaveWithoutFinishing(context, stays.player());
    ConnectedTestPlayer.finish(context, leader.player());
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void whenTheLeaderLeavesTheNextMemberIsToldTheyLead(TestContext context) {
    final ConnectedTestPlayer leader = ConnectedTestPlayer.join(context, "lead-leaves");
    final ConnectedTestPlayer heir = ConnectedTestPlayer.join(context, "lead-heir");
    crewOf(leader.player(), heir.player());
    heir.forgetReceived();

    run(leader.player(), "heistcraft crew leave");

    final List<String> told = heir.receivedMessageKeys();
    context.assertTrue(
        told.contains(NOTICE + "left") && told.contains(NOTICE + "new_leader"),
        "The heir should hear the leader left and that they lead now, got " + told);
    disband(context.getWorld().getServer(), heir.player());
    ConnectedTestPlayer.leaveWithoutFinishing(context, heir.player());
    ConnectedTestPlayer.finish(context, leader.player());
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void theListNamesTheLeaderAndNeedsACrew(TestContext context) {
    final ConnectedTestPlayer leader = ConnectedTestPlayer.join(context, "list-leader");
    final ConnectedTestPlayer mate = ConnectedTestPlayer.join(context, "list-mate");

    context.assertTrue(
        run(leader.player(), "heistcraft crew list") == 0, "Listing without a crew should fail");
    context.assertTrue(
        leader.receivedMessageKeys().contains("heistcraft.command.crew.not_in_crew"),
        "Listing without a crew should say so");
    crewOf(leader.player(), mate.player());
    mate.forgetReceived();
    run(mate.player(), "heistcraft crew list");

    final List<String> told = mate.receivedMessageKeys();
    context.assertTrue(
        told.contains(NOTICE + "list") && told.contains(NOTICE + "list.leader"),
        "The list should show the crew and mark its leader, got " + told);
    disband(context.getWorld().getServer(), leader.player(), mate.player());
    ConnectedTestPlayer.leaveWithoutFinishing(context, mate.player());
    ConnectedTestPlayer.finish(context, leader.player());
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void eachCrewmateIsSentTheListOnceAndNoCrewAfterAKick(TestContext context) {
    final ServerPlayerEntity leader = ConnectedTestPlayer.join(context, "sync-leader").player();
    final ServerPlayerEntity mate = ConnectedTestPlayer.join(context, "sync-mate").player();
    final MinecraftServer server = context.getWorld().getServer();
    final Map<UUID, List<CrewSyncPayload>> sent = new HashMap<>();
    final BiPredicate<ServerPlayerEntity, CrewSyncPayload> record =
        (viewer, payload) -> {
          if (viewer != leader && viewer != mate) {
            return false;
          }
          sent.computeIfAbsent(viewer.getUuid(), id -> new ArrayList<>()).add(payload);
          return true;
        };
    crewOf(leader, mate);

    CrewSync.refresh(server, record);
    CrewSync.refresh(server, record);
    context.assertTrue(
        onlyMate(sent.get(leader.getUuid()), mate) && onlyMate(sent.get(mate.getUuid()), leader),
        "Each should be sent the other once, got " + sent);
    run(leader, "heistcraft crew kick sync-mate");
    CrewSync.refresh(server, record);

    final List<CrewSyncPayload> toMate = sent.get(mate.getUuid());
    context.assertTrue(
        toMate.size() == 2 && toMate.get(1).equals(CrewSyncPayload.NO_CREW),
        "The kicked mate should be sent no crew, got " + toMate);
    disband(server, leader);
    ConnectedTestPlayer.leaveWithoutFinishing(context, mate);
    ConnectedTestPlayer.finish(context, leader);
  }

  private static boolean onlyMate(
      final List<CrewSyncPayload> payloads, final ServerPlayerEntity mate) {
    return payloads != null
        && payloads.size() == 1
        && payloads.get(0).mates().stream()
            .map(CrewMate::id)
            .toList()
            .equals(List.of(mate.getUuid()));
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewAndItsPlanSurviveASave(TestContext context) {
    final ServerWorld world = context.getWorld();
    final UUID leader = UUID.randomUUID();
    final UUID friend = UUID.randomUUID();
    final DimensionKey site = new DimensionKey(world.getRegistryKey(), 42L);
    final Crews crews = Crews.of(world.getServer());
    crews.change(roster -> roster.create(leader));
    crews.change(roster -> roster.invite(leader, friend, 4));
    crews.change(roster -> roster.join(friend, leader, 4));
    crews.change(roster -> roster.commit(leader, site, Map.of(friend, Role.LOCKSMITH)));
    final Crew before = crews.roster().crewOf(leader).orElseThrow();

    final Crews loaded =
        Crews.read(
            crews.writeNbt(new NbtCompound(), world.getRegistryManager()),
            world.getRegistryManager());

    context.assertTrue(
        loaded.roster().crewOf(friend).equals(Optional.of(before)),
        "The crew should load back exactly as it was saved");
    context.assertTrue(
        loaded.roster().roleOf(friend, site).equals(Optional.of(Role.LOCKSMITH)),
        "The committed role should load back with it");
    crews.change(roster -> roster.leave(friend));
    crews.change(roster -> roster.leave(leader));
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateInTheSameVaultIsFineUntilTheyLeaveIt(TestContext context) {
    final ServerPlayerEntity viewer = standingStill(context, "state-viewer", INSIDE_A);
    final ServerPlayerEntity mate = standingStill(context, "state-mate", INSIDE_B);
    final VaultSite site = siteOverTheTest(context);
    crewOf(viewer, mate);
    final MinecraftServer server = context.getWorld().getServer();

    context.runAtTick(
        OCCUPIED_TICK,
        () -> {
          context.assertTrue(
              stateOf(server, viewer, mate) == CrewState.FINE,
              "A crewmate in the same vault should be fine");
          final Vec3d outside = Vec3d.ofBottomCenter(context.getAbsolutePos(FAR));
          mate.refreshPositionAndAngles(outside.x, outside.y, outside.z, 0f, 0f);
        });
    context.runAtTick(
        OCCUPIED_TICK * 2,
        () -> {
          context.assertTrue(
              stateOf(server, viewer, mate) == CrewState.OUT,
              "A crewmate who left the vault should be out");
          disband(server, viewer, mate);
          VaultSites.of(context.getWorld()).remove(site.key());
          ConnectedTestPlayer.leaveWithoutFinishing(context, mate);
          ConnectedTestPlayer.finish(context, viewer);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void outsideAnyVaultEveryCrewmateIsOut(TestContext context) {
    final ServerPlayerEntity viewer = standingStill(context, "out-viewer", INSIDE_A);
    final ServerPlayerEntity mate = standingStill(context, "out-mate", INSIDE_B);
    final MinecraftServer server = context.getWorld().getServer();
    final UUID offline = UUID.randomUUID();
    crewOf(viewer, mate);
    Crews.of(server).change(roster -> roster.invite(viewer.getUuid(), offline, 3));
    Crews.of(server).change(roster -> roster.join(offline, viewer.getUuid(), 3));

    context.runAtTick(
        OCCUPIED_TICK,
        () -> {
          final Crew crew = Crews.of(server).roster().crewOf(viewer.getUuid()).orElseThrow();
          context.assertTrue(
              CrewViews.matesOf(server, crew, viewer).stream()
                  .allMatch(view -> view.state() == CrewState.OUT),
              "With nobody in a vault, the online and the offline mate should both be out");
          Crews.of(server).change(roster -> roster.leave(offline));
          disband(server, viewer, mate);
          ConnectedTestPlayer.leaveWithoutFinishing(context, mate);
          ConnectedTestPlayer.finish(context, viewer);
        });
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void nobodyIsInsideARetiredVault(TestContext context) {
    final ServerPlayerEntity player = standingStill(context, "retired-player", INSIDE_A);
    final VaultSite site = siteOverTheTest(context);
    final ServerWorld world = context.getWorld();

    context.runAtTick(
        OCCUPIED_TICK,
        () -> {
          context.assertTrue(
              VaultTicker.siteOf(player).equals(Optional.of(DimensionKey.of(world, site))),
              "The player should be inside the vault before it retires");
          VaultSites.of(world).updateRun(site.key(), VaultRun::asRetired);
          context.assertTrue(
              VaultTicker.siteOf(player).isEmpty(), "A retired vault should count nobody inside");
          VaultSites.of(world).remove(site.key());
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = LIMIT)
  public void everyLockpickCountsAsALocksmithsPick(TestContext context) {
    final TagKey<Item> picks = Role.kitTag("locksmith_picks");
    final List<Identifier> missing =
        Registries.ITEM.stream()
            .filter(LockpickItem.class::isInstance)
            .filter(pick -> !new ItemStack(pick).isIn(picks))
            .map(Registries.ITEM::getId)
            .toList();
    context.assertTrue(missing.isEmpty(), "These picks are not in the Locksmith's kit: " + missing);
    context.complete();
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLocksmithWithTheirKitPicksAWiderSweetSpotInTheirPlannedVault(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(VaultKit.stethoscope()));
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);
    final VaultSite site = siteOverTheTest(context);
    planRole(player, DimensionKey.of(context.getWorld(), site), Role.LOCKSMITH);

    assertPicksAt(
        context,
        player,
        site,
        DIAMOND_FOR_A_LOCKSMITH,
        "A Locksmith with picks and ears should get the wider, slower lock");
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLocksmithWithoutTheEarsPicksAtTheNormalDifficulty(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);
    final VaultSite site = siteOverTheTest(context);
    planRole(player, DimensionKey.of(context.getWorld(), site), Role.LOCKSMITH);

    assertPicksAt(
        context,
        player,
        site,
        DIAMOND_MATCHED,
        "A Locksmith missing part of the kit should get no perk");
  }

  @GameTest(templateName = LockTestSupport.DOOR_TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLocksmithInAVaultTheyDidNotPlanPicksAtTheNormalDifficulty(TestContext context) {
    final ServerPlayerEntity player = MinigameTestSupport.picker(context);
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(VaultKit.stethoscope()));
    MinigameTestSupport.lockedDoor(context, LockMetal.DIAMOND);
    final VaultSite site = siteOverTheTest(context);
    planRole(
        player,
        new DimensionKey(context.getWorld().getRegistryKey(), site.key() + 1),
        Role.LOCKSMITH);

    assertPicksAt(
        context,
        player,
        site,
        DIAMOND_MATCHED,
        "A Locksmith role planned for another vault should give no perk here");
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anArmouredMuscleGuardsTheDrillFromFurtherAway(TestContext context) {
    assertTheMusclesDrill(context, true, true, "An armoured Muscle should keep the drill running");
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aMuscleWithoutArmourGuardsOnlyAtTheNormalDistance(TestContext context) {
    assertTheMusclesDrill(
        context, false, true, "A Muscle without armour should not reach the drill");
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aMusclePlannedForAnotherVaultGuardsOnlyAtTheNormalDistance(TestContext context) {
    assertTheMusclesDrill(
        context, true, false, "A Muscle planned for another vault should not reach the drill");
  }

  private static void assertTheMusclesDrill(
      final TestContext context,
      final boolean armoured,
      final boolean plannedHere,
      final String message) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity mounter =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    mounter.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.thermalDrill()));
    rig.use(mounter);
    final BlockPos spot = rig.door().origin().north();
    final ThermalDrillBlockEntity drill = (ThermalDrillBlockEntity) world.getBlockEntity(spot);
    final Vec3d far = Vec3d.ofBottomCenter(context.getAbsolutePos(FAR));
    mounter.setNoGravity(true);
    mounter.refreshPositionAndAngles(far.x, far.y, far.z, 0f, 0f);
    final ServerPlayerEntity muscle =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, MUSCLE_POST).player();
    muscle.setNoGravity(true);
    muscle.setInvulnerable(true);
    if (armoured) {
      muscle.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
      muscle.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
      muscle.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
    }
    final double squared = muscle.squaredDistanceTo(Vec3d.ofCenter(spot));
    context.assertTrue(
        !DrillRules.guards(squared, DrillRules.GUARD_RADIUS)
            && DrillRules.guards(squared, DrillRules.MUSCLE_GUARD_RADIUS),
        "The post should be past the normal guard radius but inside the Muscle's");
    final DimensionKey here = DimensionKey.of(world, rig.site());
    planRole(
        muscle,
        plannedHere ? here : new DimensionKey(here.dimension(), here.key() + 1),
        Role.MUSCLE);

    context.runAtTick(
        OCCUPIED_TICK,
        () -> {
          final int before = drill.seconds();
          ThermalDrilling.second(world, drill);
          context.assertTrue(
              drill.seconds() == before + (armoured && plannedHere ? 1 : 0), message);
          world.removeBlock(spot, false);
          disband(world.getServer(), muscle);
          rig.finish(mounter, muscle);
        });
  }
}
