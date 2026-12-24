package com.grahambartley.heistcraft.gametest.village;

import com.grahambartley.heistcraft.awareness.AwarenessScan;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.Onlookers;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.explosive.Blasts;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.mixin.MobGoalsAccessor;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.village.theft.Village;
import com.grahambartley.heistcraft.village.theft.VillageClock;
import com.grahambartley.heistcraft.village.theft.VillageNotice;
import com.grahambartley.heistcraft.village.theft.VillageRecords;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTables;
import net.minecraft.nbt.NbtCompound;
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
  private static final BlockPos BEHIND_THE_WITNESS = new BlockPos(8, 1, 2);
  private static final BlockPos CHEST = new BlockPos(1, 1, 1);
  private static final BlockPos NEXT_TO_CHEST = new BlockPos(2, 1, 1);
  private static final BlockPos FAR_CHEST = new BlockPos(3, 1, 3);
  private static final List<BlockPos> FOUR_CHESTS =
      List.of(CHEST, new BlockPos(3, 1, 1), new BlockPos(1, 1, 3), new BlockPos(3, 1, 3));
  private static final float FACING_THE_THIEF = 90.0f;
  private static final int LIMIT = 200;
  private static final int LOOKS = 40;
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
    takeOne(player);
    context.assertTrue(isStealing(player), "Taking something out is");
    seenBy(context, villager, player);
    context.assertEquals(25, grudge(context, village, player), "Caught once");
    context.assertEquals(-25, villager.getReputation(player), "What the villager thinks");
    takeOne(player);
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
    final ServerPlayerEntity player = client.player();
    final VillagerEntity villager = villager(context);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, player, CHEST);
    villager.setHeadYaw(-FACING_THE_THIEF);
    seenBy(context, villager, player);
    context.assertEquals(0, grudge(context, village, player), "Behind their back");
    villager.setHeadYaw(FACING_THE_THIEF);
    seenBy(context, villager, player);
    context.assertEquals(25, grudge(context, village, player), "In front of their eyes");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "golem-sees", tickLimit = LIMIT)
  public void anIronGolemIsAWitnessToo(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final IronGolemEntity golem = golem(context);
    golem.setHeadYaw(FACING_THE_THIEF);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, client.player(), CHEST);
    seenBy(context, golem, client.player());
    context.assertEquals(25, grudge(context, village, client.player()), "The golem saw it");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "two-thieves", tickLimit = LIMIT)
  public void onlyTheThiefWhoWasSeenIsBlamed(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer seen = thief(context);
    final ConnectedTestPlayer unseen =
        ConnectedTestPlayer.join(context, "Unseen")
            .inSurvival()
            .standingAt(context, BEHIND_THE_WITNESS);
    final VillagerEntity villager = villager(context);
    villageChest(context, CHEST, Blocks.CHEST);
    for (final ConnectedTestPlayer thief : List.of(seen, unseen)) {
      open(context, thief.player(), CHEST);
      takeOne(thief.player());
      context.assertTrue(isStealing(thief.player()), "Each took something");
      seenBy(context, villager, thief.player());
    }
    context.assertEquals(25, grudge(context, village, seen.player()), "The one in view");
    context.assertEquals(0, grudge(context, village, unseen.player()), "The one behind");
    village.remove();
    ConnectedTestPlayer.leaveWithoutFinishing(context, unseen.player());
    ConnectedTestPlayer.finish(context, seen.player());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "tidied", tickLimit = LIMIT)
  public void onlyWhatIsKeptIsStolen(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    villageChest(context, CHEST, Blocks.CHEST);
    open(context, player, CHEST);
    final int full = filled(player);
    player.currentScreenHandler.onSlotClick(full, 0, SlotActionType.PICKUP, player);
    player.currentScreenHandler.onSlotClick(empty(player), 0, SlotActionType.PICKUP, player);
    context.assertFalse(isStealing(player), "Moving it within the chest");
    player.currentScreenHandler.onSlotClick(filled(player), 0, SlotActionType.PICKUP, player);
    context.assertFalse(isStealing(player), "Picking it up");
    player.closeHandledScreen();
    context.assertTrue(isStealing(player), "Leaving with it");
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
    final ConnectedTestPlayer client = maskedThief(context);
    final ServerPlayerEntity player = client.player();
    final VillagerEntity villager = villager(context);
    final IronGolemEntity golem = golem(context);
    context.setBlockState(BELL, Blocks.BELL);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, player, CHEST);
    seenBy(context, villager, player);
    context.assertEquals(0, grudge(context, village, player), "Nobody knows the face");
    context.assertTrue(isRinging(context), "The villager rings the bell");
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "bell-ringer", tickLimit = LIMIT)
  public void onlyAVillagerWhoIsAwakeRingsTheBell(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = maskedThief(context);
    final IronGolemEntity golem = golem(context);
    golem.setHeadYaw(FACING_THE_THIEF);
    context.assertTrue(
        Stuns.knockOut(villager(context), Stuns.SUBDUED_TICKS), "The villager is out cold");
    context.setBlockState(BELL, Blocks.BELL);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, client.player(), CHEST);
    seenBy(context, golem, client.player());
    context.assertFalse(isRinging(context), "Nobody is awake to ring it");

    villager(context);
    villageChest(context, NEXT_TO_CHEST, Blocks.CHEST);
    steal(context, client.player(), NEXT_TO_CHEST);
    seenBy(context, golem, client.player());
    context.assertTrue(isRinging(context), "Someone is now");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "rejoined", tickLimit = LIMIT)
  public void leavingTheGameDoesNotEndTheChase(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = maskedThief(context);
    final VillagerEntity villager = villager(context);
    final IronGolemEntity golem = golem(context);
    villageChest(context, CHEST, Blocks.CHEST);
    steal(context, client.player(), CHEST);
    seenBy(context, villager, client.player());
    ConnectedTestPlayer.leaveWithoutFinishing(context, client.player());
    golem.setTarget(null);
    context.waitAndRun(
        A_REMINDER,
        () -> {
          context.assertTrue(golem.getTarget() == null, "Nobody to chase");
          final ConnectedTestPlayer back =
              ConnectedTestPlayer.join(context, client.player().getGameProfile())
                  .inSurvival()
                  .standingAt(context, THIEF);
          context.waitAndRun(
              A_REMINDER,
              () -> {
                context.assertTrue(golem.getTarget() == back.player(), "It takes up the chase");
                finish(context, village, back);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "golem-comes", tickLimit = LIMIT)
  public void oneGolemADayComesToAVillageWithNoneOfItsOwn(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = maskedThief(context);
    final VillagerEntity villager = villager(context);
    final IronGolemEntity built = golem(context);
    built.setPlayerCreated(true);
    for (final BlockPos chest : List.of(CHEST, NEXT_TO_CHEST)) {
      villageChest(context, chest, Blocks.CHEST);
      steal(context, client.player(), chest);
      seenBy(context, villager, client.player());
      final List<IronGolemEntity> came =
          context
              .getWorld()
              .getEntitiesByClass(
                  IronGolemEntity.class,
                  context.getTestBox().expand(Village.REACH),
                  golem -> golem != built && golem.isAlive());
      came.forEach(golem -> golem.setAiDisabled(true));
      context.assertEquals(1, came.size(), "Golems that came");
      if (chest.equals(NEXT_TO_CHEST)) {
        came.forEach(IronGolemEntity::discard);
      } else {
        came.forEach(golem -> golem.setPlayerCreated(true));
      }
    }
    finish(context, village, client);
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "joined", tickLimit = LIMIT)
  public void aPlayersChestJoinedToTheVillagesIsStillTheirs(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    context.setBlockState(CHEST, half(ChestType.LEFT));
    context.setBlockState(NEXT_TO_CHEST, half(ChestType.RIGHT));
    chestAt(context, CHEST).setLootTable(LootTables.VILLAGE_WEAPONSMITH_CHEST, 5L);
    chestAt(context, NEXT_TO_CHEST).setStack(0, new ItemStack(Items.DIAMOND));
    open(context, player, CHEST);
    context.assertEquals(54 + 36, player.currentScreenHandler.slots.size(), "One big chest");
    take(player, slotOf(player, Items.DIAMOND));
    context.assertFalse(isStealing(player), "Their own half");
    take(player, filled(player));
    context.assertTrue(isStealing(player), "The village's half");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "carried", tickLimit = LIMIT)
  public void aChestIsTheVillagesAfterALoadButNotOnceCarriedElsewhere(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();

    villageChest(context, CHEST, Blocks.CHEST);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STICK));
    player.setSneaking(true);
    use(context, player, CHEST);
    player.setSneaking(false);
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    moveChest(context, CHEST, FAR_CHEST);
    steal(context, player, FAR_CHEST);
    context.assertFalse(isStealing(player), "Unopened, and carried to somewhere else");

    villageChest(context, CHEST, Blocks.CHEST);
    open(context, player, CHEST);
    player.closeHandledScreen();
    moveChest(context, CHEST, CHEST);
    steal(context, player, CHEST);
    context.assertTrue(isStealing(player), "Saved and loaded where it always was");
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

    CrimeLog.shared().forgetPlayer(player.getUuid());
    villageChest(context, CHEST, Blocks.CHEST);
    open(context, player, CHEST);
    player.closeHandledScreen();
    context.assertFalse(isStealing(player), "Only looked at so far");
    player.interactionManager.tryBreakBlock(context.getAbsolutePos(CHEST));
    context.assertTrue(isStealing(player), "Breaking it with its loot rolled");
    finish(context, village, client);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH + "blast", tickLimit = LIMIT)
  public void blowingUpAVillageChestIsATheft(final TestContext context) {
    final TestVillage village = TestVillage.around(context);
    final ConnectedTestPlayer client = thief(context);
    final ServerPlayerEntity player = client.player();
    player.setInvulnerable(true);
    villageChest(context, CHEST, Blocks.CHEST);
    final Vec3d at = Vec3d.ofCenter(context.getAbsolutePos(CHEST));

    context
        .getWorld()
        .createExplosion(player, at.x, at.y, at.z, 1.0f, World.ExplosionSourceType.TRIGGER);
    context.expectBlock(Blocks.CHEST, CHEST);
    context.assertFalse(isStealing(player), "A gust of wind breaks no chest");

    final TntEntity grenade = context.spawnEntity(EntityType.TNT, CHEST);
    Blasts.explode(context.getWorld(), grenade, player, at, Blasts.FRAG_POWER);
    grenade.discard();
    context.expectBlock(Blocks.AIR, CHEST);
    context.assertTrue(isStealing(player), "The grenade was the player's");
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

  private static ConnectedTestPlayer maskedThief(final TestContext context) {
    final ConnectedTestPlayer client = thief(context);
    client.player().equipStack(EquipmentSlot.HEAD, new ItemStack(HeistGear.heistMask()));
    return client;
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

  private static boolean isRinging(final TestContext context) {
    return context.<BellBlockEntity>getBlockEntity(BELL).ringing;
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

  private static BlockState half(final ChestType side) {
    return Blocks.CHEST.getDefaultState().with(ChestBlock.CHEST_TYPE, side);
  }

  private static void moveChest(final TestContext context, final BlockPos from, final BlockPos to) {
    final NbtCompound saved =
        chestAt(context, from).createNbt(context.getWorld().getRegistryManager());
    chestAt(context, from).clear();
    context.setBlockState(from, Blocks.AIR);
    context.setBlockState(to, Blocks.CHEST);
    chestAt(context, to).read(saved, context.getWorld().getRegistryManager());
  }

  private static void open(
      final TestContext context, final ServerPlayerEntity player, final BlockPos pos) {
    use(context, player, pos);
    context.assertTrue(
        player.currentScreenHandler != player.playerScreenHandler, "The chest did not open");
  }

  private static void use(
      final TestContext context, final ServerPlayerEntity player, final BlockPos pos) {
    final BlockPos at = context.getAbsolutePos(pos);
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(at.toCenterPos(), Direction.UP, at, false));
  }

  private static void take(final ServerPlayerEntity player, final int slot) {
    player.currentScreenHandler.onSlotClick(slot, 0, SlotActionType.QUICK_MOVE, player);
  }

  private static void takeOne(final ServerPlayerEntity player) {
    take(player, filled(player));
  }

  private static void steal(
      final TestContext context, final ServerPlayerEntity player, final BlockPos pos) {
    open(context, player, pos);
    for (int slot = 0; slot < chestAt(context, pos).size(); slot++) {
      take(player, slot);
    }
    context.assertTrue(chestAt(context, pos).isEmpty(), "Everything was taken");
    player.closeHandledScreen();
  }

  private static int filled(final ServerPlayerEntity player) {
    return firstSlot(player, Slot::hasStack);
  }

  private static int empty(final ServerPlayerEntity player) {
    return firstSlot(player, slot -> !slot.hasStack());
  }

  private static int slotOf(final ServerPlayerEntity player, final Item item) {
    return firstSlot(player, slot -> slot.getStack().isOf(item));
  }

  private static int firstSlot(final ServerPlayerEntity player, final Predicate<Slot> wanted) {
    return player.currentScreenHandler.slots.stream().filter(wanted).findFirst().orElseThrow().id;
  }

  private static boolean isStealing(final ServerPlayerEntity player) {
    return CrimeLog.shared()
        .drawsNotice(player.getUuid(), Onlookers.VILLAGE, player.getServer().getTicks());
  }

  private static void seenBy(
      final TestContext context, final LivingEntity witness, final ServerPlayerEntity player) {
    for (int look = 0; look < LOOKS && !HeistWatchers.alertedTo(witness, player); look++) {
      AwarenessScan.watch(context.getWorld(), player, Onlookers.VILLAGE);
    }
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
