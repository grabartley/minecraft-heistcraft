package com.grahambartley.heistcraft.gametest.village;

import com.grahambartley.heistcraft.awareness.AwarenessScan;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.Onlookers;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.mixin.MobGoalsAccessor;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.village.theft.Village;
import com.grahambartley.heistcraft.village.theft.VillageClock;
import com.grahambartley.heistcraft.village.theft.VillageNotice;
import com.grahambartley.heistcraft.village.theft.VillageRecords;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTables;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class VillageTheftGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "village-theft-";
  private static final BlockPos THIEF = new BlockPos(1, 1, 2);
  private static final BlockPos WITNESS = new BlockPos(7, 1, 2);
  private static final BlockPos GOLEM = new BlockPos(5, 1, 2);
  private static final BlockPos BELL = new BlockPos(7, 1, 1);
  private static final BlockPos CHEST = new BlockPos(1, 1, 1);
  private static final List<BlockPos> FOUR_CHESTS =
      List.of(CHEST, new BlockPos(3, 1, 1), new BlockPos(1, 1, 3), new BlockPos(3, 1, 3));
  private static final float FACING_THE_THIEF = 90.0f;
  private static final int LIMIT = 200;
  private static final int BOTH_NOTICES = 60;
  private static final int A_REMINDER = 20;
  private static final long DAY = 24000L;

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "seen", tickLimit = LIMIT)
  public void aSeenTheftCostsTwentyFiveOnceHoweverMuchIsTaken(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    final VillagerEntity villager = villager(context);
    villageChest(context, CHEST, Blocks.CHEST);

    open(context, player, CHEST);
    context.assertFalse(isStealing(player), "Looking inside is not a theft");
    player.currentScreenHandler.onSlotClick(filled(player), 0, SlotActionType.QUICK_MOVE, player);
    context.assertTrue(isStealing(player), "Taking something out is");
    seenBy(context, villager, player);
    context.assertEquals(25, grudge(context, village, player), "Caught once");
    context.assertEquals(-25, villager.getReputation(player), "What the villager thinks");
    player.currentScreenHandler.onSlotClick(filled(player), 0, SlotActionType.QUICK_MOVE, player);
    seenBy(context, villager, player);
    context.assertEquals(25, grudge(context, village, player), "More from the same chest");
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "The Order does not care");
    context.waitAndRun(
        BOTH_NOTICES,
        () -> {
          context.assertEquals(1L, shown(client, VillageNotice.CAUGHT), "Times told");
          context.assertEquals(1L, heard(client, VillageNotice.CAUGHT), "Times heard");
          finish(context, village, client);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "unseen", tickLimit = LIMIT)
  public void aTheftNobodySeesCostsNothing(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final VillagerEntity villager = villager(context);
    villager.setHeadYaw(-FACING_THE_THIEF);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, client.player(), CHEST);
    AwarenessScan.watch(context.getWorld(), client.player(), Onlookers.VILLAGE);
    context.assertEquals(0, grudge(context, village, client.player()), "Behind their back");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "golems", tickLimit = LIMIT)
  public void fourChestsBringTheGolemsAndFiveDaysAreEnoughToBeForgiven(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    final VillagerEntity villager = villager(context);
    final IronGolemEntity golem = golem(context);
    final Goal defends = defends(golem);
    for (final BlockPos chest : FOUR_CHESTS) {
      context.assertFalse(defends.canStart(), "Fewer than four chests");
      villageChest(context, chest, Blocks.CHEST);
      steal(context, player, chest);
      seenBy(context, villager, player);
    }
    context.assertEquals(100, grudge(context, village, player), "Four chests");
    context.assertTrue(defends.canStart(), "The golem turns on the thief");
    defends.start();
    context.assertTrue(golem.getTarget() == player, "It goes for the thief");
    VillageClock.pass(context.getWorld().getServer(), DAY);
    context.assertTrue(golem.getTarget() == null, "It stops once the grudge is under 100");
    context.assertFalse(defends.canStart(), "And does not start again");
    VillageClock.pass(context.getWorld().getServer(), 4 * DAY - 1);
    context.assertEquals(20, grudge(context, village, player), "Just short of five days");
    VillageClock.pass(context.getWorld().getServer(), 1);
    context.assertEquals(0, villager.getReputation(player), "Five days");
    context.waitAndRun(
        2 * BOTH_NOTICES,
        () -> {
          for (final VillageNotice notice : VillageNotice.values()) {
            context.assertEquals(1L, shown(client, notice), notice + " shown");
            context.assertEquals(1L, heard(client, notice), notice + " heard");
          }
          finish(context, village, client);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "masked", tickLimit = LIMIT)
  public void aMaskedThiefIsChasedAndNotRemembered(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    player.equipStack(EquipmentSlot.HEAD, new ItemStack(HeistGear.heistMask()));
    final VillagerEntity villager = villager(context);
    final IronGolemEntity golem = golem(context);
    context.setBlockState(BELL, Blocks.BELL);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, player, CHEST);
    seenBy(context, villager, player);
    context.assertEquals(0, grudge(context, village, player), "Nobody knows the face");
    context.assertTrue(
        context.<BellBlockEntity>getBlockEntity(BELL).ringing, "The villager rings the bell");
    context.waitAndRun(
        A_REMINDER,
        () -> {
          context.assertTrue(golem.getTarget() == player, "The golem goes for the mask");
          player.setPosition(player.getPos().add(0.0, 500.0, 0.0));
          context.waitAndRun(
              BOTH_NOTICES,
              () -> {
                context.assertTrue(golem.getTarget() == null, "The thief got away");
                context.assertEquals(1L, shown(client, VillageNotice.CAUGHT), "Told of it");
                context.assertEquals(1L, shown(client, VillageNotice.GOLEMS), "And the golems");
                finish(context, village, client);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "owned", tickLimit = LIMIT)
  public void onlyAChestTheVillageCameWithIsItsOwn(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();

    context.setBlockState(CHEST, Blocks.CHEST);
    chestAt(context, CHEST).setStack(0, new ItemStack(Items.BREAD, 3));
    steal(context, player, CHEST);
    context.assertFalse(isStealing(player), "A chest a player placed is theirs to use");

    villageChest(context, CHEST, Blocks.BARREL);
    open(context, player, CHEST);
    chestAt(context, CHEST).clear();
    player.closeHandledScreen();
    open(context, player, CHEST);
    player.closeHandledScreen();
    chestAt(context, CHEST).setStack(0, new ItemStack(Items.BREAD, 3));
    steal(context, player, CHEST);
    context.assertFalse(isStealing(player), "One that was emptied is an ordinary one");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "broken", tickLimit = LIMIT)
  public void breakingAVillageChestIsATheftWhetherOrNotItWasOpened(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    villageChest(context, CHEST, Blocks.CHEST);
    player.interactionManager.tryBreakBlock(context.getAbsolutePos(CHEST));
    context.assertTrue(isStealing(player), "Breaking it unopened");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "blast", tickLimit = LIMIT)
  public void blowingUpAVillageChestIsATheft(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    villageChest(context, CHEST, Blocks.CHEST);
    final Vec3d at = Vec3d.ofCenter(context.getAbsolutePos(CHEST));
    player.setInvulnerable(true);
    context
        .getWorld()
        .createExplosion(player, at.x, at.y, at.z, 1.0f, World.ExplosionSourceType.TNT);
    context.expectBlock(Blocks.AIR, CHEST);
    context.assertTrue(isStealing(player), "The blast was the player's");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "off", tickLimit = LIMIT)
  public void turnedOffEveryChestIsFree(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    villageChest(context, CHEST, Blocks.CHEST);
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig config = service.get();
    try {
      service.update(config.withJobs(config.jobs().withVillageChestsOwned(false)));
      steal(context, client.player(), CHEST);
      context.assertFalse(isStealing(client.player()), "The setting is off");
    } finally {
      service.update(config);
    }
    finish(context, village, client);
  }

  private static ConnectedTestPlayer thief(final TestContext context) {
    return ConnectedTestPlayer.join(context)
        .listeningTo(RangedSoundPayload.ID)
        .inSurvival()
        .standingAt(context, THIEF);
  }

  private static VillagerEntity villager(final TestContext context) {
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, WITNESS);
    villager.setAiDisabled(true);
    villager.setHeadYaw(FACING_THE_THIEF);
    return villager;
  }

  private static IronGolemEntity golem(final TestContext context) {
    final IronGolemEntity golem = context.spawnEntity(EntityType.IRON_GOLEM, GOLEM);
    golem.setAiDisabled(true);
    golem.setHeadYaw(-FACING_THE_THIEF);
    return golem;
  }

  private static Goal defends(final IronGolemEntity golem) {
    return ((MobGoalsAccessor) golem)
        .getTargetSelector().getGoals().stream()
            .map(PrioritizedGoal::getGoal)
            .filter(TrackIronGolemTargetGoal.class::isInstance)
            .findFirst()
            .orElseThrow();
  }

  private static LootableContainerBlockEntity chestAt(
      final TestContext context, final BlockPos pos) {
    return context.getBlockEntity(pos);
  }

  private static void villageChest(
      final TestContext context, final BlockPos pos, final Block kind) {
    context.setBlockState(pos, kind);
    chestAt(context, pos).setLootTable(LootTables.VILLAGE_WEAPONSMITH_CHEST, 5L);
  }

  private static void open(
      final TestContext context, final ServerPlayerEntity player, final BlockPos pos) {
    final BlockPos at = context.getAbsolutePos(pos);
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        ItemStack.EMPTY,
        Hand.MAIN_HAND,
        new BlockHitResult(at.toCenterPos(), Direction.UP, at, false));
  }

  private static void steal(
      final TestContext context, final ServerPlayerEntity player, final BlockPos pos) {
    open(context, player, pos);
    for (int slot = 0; slot < chestAt(context, pos).size(); slot++) {
      player.currentScreenHandler.onSlotClick(slot, 0, SlotActionType.QUICK_MOVE, player);
    }
    context.assertTrue(chestAt(context, pos).isEmpty(), "Everything was taken");
    player.closeHandledScreen();
  }

  private static int filled(final ServerPlayerEntity player) {
    return player.currentScreenHandler.slots.stream()
        .filter(Slot::hasStack)
        .findFirst()
        .orElseThrow()
        .id;
  }

  private static boolean isStealing(final ServerPlayerEntity player) {
    return CrimeLog.shared()
        .drawsNotice(player.getUuid(), Onlookers.VILLAGE, player.getServer().getTicks());
  }

  private static void seenBy(
      final TestContext context, final VillagerEntity villager, final ServerPlayerEntity player) {
    HeistWatchers.alert(villager, player);
    AwarenessScan.watch(context.getWorld(), player, Onlookers.VILLAGE);
  }

  private static int grudge(
      final TestContext context, final TestVillage village, final ServerPlayerEntity player) {
    final Village ours = Village.at(context.getWorld(), village.inside()).orElseThrow();
    return VillageRecords.of(context.getWorld()).of(ours).against(player.getUuid()).value();
  }

  private static long shown(final ConnectedTestPlayer client, final VillageNotice notice) {
    return client.receivedMessageKeys().stream().filter(notice.key()::equals).count();
  }

  private static long heard(final ConnectedTestPlayer client, final VillageNotice notice) {
    return client.receivedSounds().stream()
        .filter(sound -> sound.sound().equals(notice.cue().sound().getId()))
        .count();
  }

  private static void finish(
      final TestContext context, final TestVillage village, final ConnectedTestPlayer client) {
    village.remove();
    ConnectedTestPlayer.finish(context, client.player());
  }
}
