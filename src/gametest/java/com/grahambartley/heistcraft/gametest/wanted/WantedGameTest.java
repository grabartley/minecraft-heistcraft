package com.grahambartley.heistcraft.gametest.wanted;

import static com.grahambartley.heistcraft.gametest.wanted.WantedTestSupport.sees;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.fence.FenceNotice;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.mixin.MobGoalsAccessor;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.failsafe.FailsafeClock;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import com.grahambartley.heistcraft.wanted.WantedClock;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import com.grahambartley.heistcraft.wanted.bounty.BountyParties;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.PrioritizedGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.VillagerType;

public final class WantedGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "wanted";
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final int ASKED = 10;
  private static final float PRICE_PER_REPUTATION = 0.2f;
  private static final int ASKED_AFTER_ONE_BLOW = 15;
  private static final int BLOWS_TO_ANGER_A_GOLEM = 4;
  private static final String CLOCK_BATCH = "wanted-clock";
  private static final float FACING_THE_PLAYER = 90.0f;
  private static final int SETTLE_TICKS = 8;

  private static ServerPlayerEntity player(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
  }

  private static CountingOrderEntity guard(final TestContext context) {
    final CountingOrderEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, RIGHT);
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_THE_PLAYER);
    return guard;
  }

  private static CountingOrderEntity guardOf(final TestContext context, final VaultTestRig rig) {
    final CountingOrderEntity guard = guard(context);
    guard.stationAt(rig.site(), context.getAbsolutePos(RIGHT));
    return guard;
  }

  private static VillagerEntity farmer(final TestContext context) {
    final VillagerEntity farmer = context.spawnEntity(EntityType.VILLAGER, MIDDLE);
    farmer.setAiDisabled(true);
    farmer.setVillagerData(new VillagerData(VillagerType.PLAINS, VillagerProfession.FARMER, 1));
    final TradeOfferList offers = new TradeOfferList();
    offers.add(
        new TradeOffer(
            new TradedItem(Items.EMERALD, ASKED),
            new ItemStack(Items.BREAD),
            9,
            1,
            PRICE_PER_REPUTATION));
    farmer.setOffers(offers);
    return farmer;
  }

  private static int askedOf(final ServerPlayerEntity player, final VillagerEntity farmer) {
    farmer.interactMob(player, Hand.MAIN_HAND);
    final int asked = farmer.getOffers().getFirst().getDisplayedFirstBuyItem().getCount();
    player.closeHandledScreen();
    return asked;
  }

  private static boolean goesFor(
      final IronGolemEntity golem, final Class<? extends Goal> kind, final LivingEntity target) {
    final Goal goal =
        ((MobGoalsAccessor) golem)
            .getTargetSelector().getGoals().stream()
                .map(PrioritizedGoal::getGoal)
                .filter(kind::isInstance)
                .findFirst()
                .orElseThrow();
    if (!goal.canStart()) {
      return false;
    }
    goal.start();
    return golem.getTarget() == target;
  }

  private static long klaxons(final ConnectedTestPlayer client) {
    return client.receivedSounds().stream()
        .filter(sound -> sound.sound().equals(DoorSoundEvents.VAULT_KLAXON.getId()))
        .count();
  }

  private static void wearing(
      final ServerPlayerEntity player, final EquipmentSlot slot, final ItemStack stack) {
    player.equipStack(slot, stack);
    player.playerTick();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aRaiseSoundsTheKlaxonOnce(final TestContext context) {
    final ConnectedTestPlayer client =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT);
    final ServerPlayerEntity player = client.player();
    final CountingOrderEntity guard = guard(context);
    sees(guard, player, Crime.FIGHTING);
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "A seen crime");
    context.assertEquals(1L, klaxons(client), "A raise sounds the klaxon");
    sees(guard, player, Crime.FIGHTING);
    context.assertEquals(1L, klaxons(client), "The same level again does not");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aVillagerChargesAHuntedPlayerTheNormalPrice(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context);
    sees(guard, player, Crime.KILLING);
    sees(guard, player, Crime.KILLING);
    context.assertEquals(WantedRecord.HUNTED, WantedLevels.of(player), "Two seen killings");
    final VillagerEntity farmer = farmer(context);
    farmer.interactMob(player, Hand.MAIN_HAND);
    context.assertTrue(farmer.getCustomer() == player, "He trades with the player");
    player.closeHandledScreen();
    context.assertEquals(ASKED, askedOf(player, farmer), "He asks the normal price");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aBlowToAVillagerOrAGolemIsBetweenThemAndThePlayer(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guardOf(context, rig);
    final VillagerEntity farmer = farmer(context);
    final IronGolemEntity golem = context.spawnEntity(EntityType.IRON_GOLEM, MIDDLE);
    golem.setAiDisabled(true);
    golem.age = 1;
    HeistWatchers.alert(guard, player);
    strike(farmer, player);
    context.assertEquals(
        ASKED_AFTER_ONE_BLOW, askedOf(player, farmer), "The villager he struck asks for more");
    context.assertFalse(
        goesFor(golem, TrackIronGolemTargetGoal.class, player), "One blow is not a grudge");
    for (int blow = 1; blow < BLOWS_TO_ANGER_A_GOLEM; blow++) {
      farmer.timeUntilRegen = 0;
      strike(farmer, player);
    }
    context.assertTrue(
        goesFor(golem, TrackIronGolemTargetGoal.class, player), "The golem defends the villager");
    golem.setTarget(null);
    context.assertFalse(goesFor(golem, RevengeGoal.class, player), "Nobody has struck the golem");
    strike(golem, player);
    context.assertTrue(goesFor(golem, RevengeGoal.class, player), "The golem he struck hits back");
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertEquals(
              WantedRecord.NONE, WantedLevels.of(player), "The guard who saw it does not care");
          context.assertEquals(0, rig.site().run().heat(), "Nor does the vault");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void armourThatStingsBackIsNoCrime(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity onlooker = guardOf(context, rig);
    HeistWatchers.alert(onlooker, player);
    final CountingOrderEntity stung = guardOf(context, rig);
    stung.damage(player.getDamageSources().thorns(player), 1.0f);
    stung.timeUntilRegen = 0;
    stung.damage(player.getDamageSources().thorns(player), Float.MAX_VALUE);
    context.assertTrue(stung.isDead(), "The thorns killed him");
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "Nobody attacked");
          strike(onlooker, player);
          context.waitAndRun(
              SETTLE_TICKS,
              () -> {
                context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "A blow");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aGuardWhoFallsToHisDeathWasKilled(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = player(context);
    HeistWatchers.alert(guardOf(context, rig), player);
    final CountingOrderEntity victim = guardOf(context, rig);
    strike(victim, player);
    victim.timeUntilRegen = 0;
    victim.damage(player.getDamageSources().fall(), Float.MAX_VALUE);
    context.assertTrue(victim.isDead(), "The fall killed him");
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertEquals(WantedRecord.NOTORIOUS, WantedLevels.of(player), "A killing");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aHeistMaskHidesWhoDidIt(final TestContext context) {
    hidesWhoDidIt(context, HeistGear.heistMask());
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aReserveMaskHidesWhoDidIt(final TestContext context) {
    hidesWhoDidIt(context, UniqueItems.reserveMask());
  }

  private static void hidesWhoDidIt(final TestContext context, final Item mask) {
    final ServerPlayerEntity player = player(context);
    player.equipStack(EquipmentSlot.HEAD, new ItemStack(mask));
    sees(guard(context), player, Crime.KILLING);
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "Nobody saw a face");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aFenceSellsALowerLevel(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    sees(guard(context), player, Crime.KILLING);
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(RIGHT));
    fence.setAiDisabled(true);
    fence.interactMob(player, Hand.MAIN_HAND);
    context.assertTrue(fence.getCustomer() == player, "A Fence deals with anyone");
    final TradeOffer notice =
        fence.getOffers().stream().filter(FenceNotice::isSoldBy).findFirst().orElseThrow();
    context.assertEquals(16, notice.getFirstBuyItem().count(), "The price at level 2");
    fence.trade(notice);
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "One level lower");
    player.closeHandledScreen();
    fence.discard();
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aNewLevelEndsATradeWithAFenceAndNoOther(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity guard = guard(context);
    final VillagerEntity farmer = farmer(context);
    farmer.interactMob(player, Hand.MAIN_HAND);
    sees(guard, player, Crime.FIGHTING);
    context.assertTrue(farmer.getCustomer() == player, "His prices are the same at any level");
    player.closeHandledScreen();
    final VillagerEntity fence = Fences.spawnAt(context.getWorld(), context.getAbsolutePos(MIDDLE));
    fence.setAiDisabled(true);
    fence.interactMob(player, Hand.MAIN_HAND);
    sees(guard, player, Crime.FIGHTING);
    context.assertTrue(fence.getCustomer() == player, "The same level again changes no price");
    sees(guard, player, Crime.KILLING);
    context.assertTrue(fence.getCustomer() == null, "A new level changes what a notice costs");
    fence.discard();
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aRunningFailsafeMarksTheUnmaskedInTheWard(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity outside = player(context);
    final ServerPlayerEntity inside =
        ConnectedTestPlayer.join(context, "wanted-inside")
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    final ServerPlayerEntity masked =
        ConnectedTestPlayer.join(context, "wanted-masked")
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    masked.equipStack(EquipmentSlot.HEAD, new ItemStack(HeistGear.heistMask()));
    final ServerWorld world = context.getWorld();
    rig.heatTo(95);
    FailsafeClock.second(world, rig.site());
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(inside), "While it only warns");
    VaultSites.of(world)
        .updateRun(rig.site().key(), run -> run.withFailsafe(world.getTime(), 0, 0L));
    FailsafeClock.second(world, rig.site());
    context.assertEquals(WantedRecord.HUNTED, WantedLevels.of(inside), "In the ward");
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(masked), "In the ward, masked");
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(outside), "Outside the ward");
    rig.heatTo(0);
    rig.finish(outside, inside, masked);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void twoNewClothesOutOfSightShedALevel(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity witness = guard(context);
    sees(witness, player, Crime.FIGHTING);
    witness.discard();
    wearing(player, EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "One item fools nobody");
    wearing(player, EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "Two items do");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void clothesChangedInFrontOfAWitnessFoolNobody(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final CountingOrderEntity witness = guard(context);
    sees(witness, player, Crime.FIGHTING);
    HeistWatchers.alert(witness, player);
    context.assertTrue(
        HeistWatchers.isSeen(context.getWorld(), player), "The witness is looking at the player");
    wearing(player, EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
    wearing(player, EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "He saw both changes");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void dyingIsNoDisguise(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    wearing(player, EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
    wearing(player, EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
    final CountingOrderEntity witness = guard(context);
    sees(witness, player, Crime.FIGHTING);
    witness.discard();
    player.kill();
    final ServerPlayerEntity back =
        player
            .getServer()
            .getPlayerManager()
            .respawnPlayer(player, false, Entity.RemovalReason.KILLED);
    context.assertTrue(
        back.getEquippedStack(EquipmentSlot.CHEST).isEmpty(), "The clothes were lost");
    wearing(back, EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(back), "One item since the death");
    ConnectedTestPlayer.finish(context, back);
  }

  @GameTest(templateName = TEMPLATE, batchId = CLOCK_BATCH, tickLimit = 40)
  public void aLevelFallsWithTimeAndTwiceAsFastInHiding(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final MinecraftServer server = player.getServer();
    final CountingOrderEntity witness = guard(context);
    final long day = 24000L;

    sees(witness, player, Crime.FIGHTING);
    WantedClock.pass(server, 2 * day - 1);
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "Just short of two days");
    WantedClock.pass(server, 1);
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "Two days");

    sees(witness, player, Crime.FIGHTING);
    player.setPosition(player.getPos().add(1001.0, 0.0, 0.0));
    WantedClock.pass(server, day);
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "One day far away");

    player.setPosition(player.getPos().add(-1001.0, 0.0, 0.0));
    sees(witness, player, Crime.FIGHTING);
    context.setBlockState(RIGHT, Blocks.PURPLE_BED);
    player.setSleepingPosition(context.getAbsolutePos(RIGHT));
    WantedClock.pass(server, day);
    player.clearSleepingPosition();
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "One day in a safe bed");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = CLOCK_BATCH + "-off", tickLimit = 40)
  public void turningWantedLevelsOffHoldsThemStill(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final MinecraftServer server = player.getServer();
    final ServerWorld overworld = server.getOverworld();
    final CountingOrderEntity witness = guard(context);
    sees(witness, player, Crime.FIGHTING);
    WantedClock.second(server, true);
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig config = service.get();
    final long time = overworld.getTimeOfDay();
    try {
      service.update(config.withWanted(config.wanted().withWantedEnabled(false)));
      context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "Off");
      sees(witness, player, Crime.KILLING);
      overworld.setTimeOfDay(time + 24000L * 6);
      WantedClock.second(server, false);
      service.update(config);
      WantedClock.second(server, true);
      context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "On again, as it was");
    } finally {
      service.update(config);
      overworld.setTimeOfDay(time);
    }
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aBountyPartyHuntsUntilTheLevelFalls(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final ServerPlayerEntity bystander =
        ConnectedTestPlayer.join(context, "wanted-bystander")
            .inSurvival()
            .standingAt(context, LEFT)
            .player();
    final CountingOrderEntity witness = guard(context);
    sees(witness, player, Crime.KILLING);
    sees(witness, player, Crime.KILLING);
    context.assertEquals(WantedRecord.HUNTED, WantedLevels.of(player), "Two killings");
    context.assertTrue(
        BountyParties.sendTo(
            player,
            Stream.of(RIGHT, RIGHT.south(), RIGHT.west(), RIGHT.west().south())
                .map(context::getAbsolutePos)
                .toList()),
        "A party is sent");
    final WantedRecords records = WantedRecords.of(player.getServer());
    final BountyParty party =
        records.parties().stream()
            .filter(found -> found.target().equals(player.getUuid()))
            .findFirst()
            .orElseThrow();
    final List<CountingOrderEntity> members =
        party.members().stream().map(id -> member(player, id)).toList();
    members.forEach(member -> member.setAiDisabled(true));
    context.assertEquals(
        List.of(
            VaultEnemies.BAILIFF, VaultEnemies.TURNKEY, VaultEnemies.TURNKEY, VaultEnemies.TURNKEY),
        members.stream().map(Entity::getType).toList(),
        "The party");
    for (final CountingOrderEntity member : members) {
      HeistWatchers.alert(member, bystander);
      context.assertTrue(member.huntsOnSight(player), "He is after the player");
      context.assertFalse(member.huntsOnSight(bystander), "And nobody else");
      context.assertFalse(member.followsWhileAlerted(bystander), "Nor does he follow them");
    }
    WantedLevels.lower(player);
    BountyParties.second(player.getServer());
    context.assertFalse(records.isHunting(party.id()), "The hunt is off");
    context.assertTrue(members.stream().allMatch(Entity::isRemoved), "The party is gone");
    ConnectedTestPlayer.leaveWithoutFinishing(context, player);
    ConnectedTestPlayer.finish(context, bystander);
  }

  private static void strike(final LivingEntity victim, final ServerPlayerEntity player) {
    victim.damage(player.getDamageSources().playerAttack(player), 1.0f);
  }

  private static CountingOrderEntity member(final ServerPlayerEntity player, final UUID id) {
    return (CountingOrderEntity) player.getServerWorld().getEntity(id);
  }
}
