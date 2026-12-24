package com.grahambartley.heistcraft.gametest.wanted;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.CrimeReports;
import com.grahambartley.heistcraft.awareness.GolemGrudgeGoal;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.fence.FenceNotice;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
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
import com.grahambartley.heistcraft.wanted.WantedPrices;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import com.grahambartley.heistcraft.wanted.bounty.BountyParties;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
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
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final String CLOCK_BATCH = "wanted-clock";
  private static final float FACING_THE_PLAYER = 90.0f;
  private static final int SETTLE_TICKS = 8;

  private static ServerPlayerEntity player(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
  }

  private static VillagerEntity villager(final TestContext context) {
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, RIGHT);
    villager.setAiDisabled(true);
    return villager;
  }

  private static VillagerEntity alertedOnlooker(
      final TestContext context, final ServerPlayerEntity player) {
    final VillagerEntity onlooker = villager(context);
    onlooker.setHeadYaw(FACING_THE_PLAYER);
    HeistWatchers.alert(onlooker, player);
    return onlooker;
  }

  private static VillagerEntity farmer(final TestContext context) {
    final VillagerEntity farmer = villager(context);
    farmer.setVillagerData(new VillagerData(VillagerType.PLAINS, VillagerProfession.FARMER, 1));
    final TradeOfferList offers = new TradeOfferList();
    offers.add(
        new TradeOffer(new TradedItem(Items.EMERALD, 10), new ItemStack(Items.BREAD), 9, 1, 0f));
    farmer.setOffers(offers);
    return farmer;
  }

  private static void sees(
      final VillagerEntity witness, final ServerPlayerEntity player, final Crime crime) {
    CrimeReports.seen(
        player.getServerWorld(),
        witness,
        player,
        new CrimeLog.Witnessed(
            new CrimeLog.Act(crime, Optional.empty(), player.getServer().getTicks(), false), true));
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
  public void aWitnessedCrimeRaisesPricesAndAKillingEndsTrade(final TestContext context) {
    final ConnectedTestPlayer client =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT);
    final ServerPlayerEntity player = client.player();
    final VillagerEntity farmer = farmer(context);
    sees(farmer, player, Crime.FIGHTING);
    context.assertEquals(1L, klaxons(client), "A raise sounds the klaxon");
    sees(farmer, player, Crime.FIGHTING);
    context.assertEquals(1L, klaxons(client), "The same level again does not");
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "A seen crime");
    farmer.interactMob(player, Hand.MAIN_HAND);
    context.assertTrue(farmer.getCustomer() == player, "He still trades");
    context.assertEquals(
        15,
        farmer.getOffers().getFirst().getDisplayedFirstBuyItem().getCount(),
        "He charges half as much again");
    sees(farmer, player, Crime.KILLING);
    context.assertTrue(farmer.getCustomer() == null, "The open trade is over");
    context.assertEquals(WantedRecord.SHUNNED, WantedLevels.of(player), "A seen killing");
    farmer.interactMob(player, Hand.MAIN_HAND);
    context.assertTrue(farmer.getCustomer() == null, "He will not trade");
    ConnectedTestPlayer.finish(context, player);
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
    sees(villager(context), player, Crime.KILLING);
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "Nobody saw a face");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aFenceSellsALowerLevel(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    sees(villager(context), player, Crime.KILLING);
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
    final VillagerEntity witness = villager(context);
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
    final VillagerEntity witness = villager(context);
    witness.setHeadYaw(FACING_THE_PLAYER);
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
    final VillagerEntity witness = villager(context);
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void anAlertedGolemGoesForAShunnedPlayer(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final IronGolemEntity golem = context.spawnEntity(EntityType.IRON_GOLEM, RIGHT);
    golem.setAiDisabled(true);
    final GolemGrudgeGoal grudge = new GolemGrudgeGoal(golem);
    final VillagerEntity witness = villager(context);
    sees(witness, player, Crime.FIGHTING);
    HeistWatchers.alert(golem, player);
    context.assertFalse(grudge.canStart(), "Level 1 is no reason to attack");
    sees(witness, player, Crime.KILLING);
    context.assertTrue(grudge.canStart(), "Level 2 is");
    grudge.start();
    context.assertTrue(golem.getTarget() == player, "He goes for the player");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aWeaponUsedOnAVillagerIsACrimeAnywhere(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final VillagerEntity villager = villager(context);
    villager.setHeadYaw(FACING_THE_PLAYER);
    strike(villager, player);
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "A bare hand");
          player.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
          villager.timeUntilRegen = 0;
          strike(villager, player);
          context.waitAndRun(
              SETTLE_TICKS,
              () -> {
                context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "A sword");
                ConnectedTestPlayer.finish(context, player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aSnowballIsNoWeaponButAnArrowIs(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final VillagerEntity villager = villager(context);
    villager.setHeadYaw(FACING_THE_PLAYER);
    final SnowballEntity snowball = new SnowballEntity(player.getWorld(), player);
    villager.damage(player.getDamageSources().thrown(snowball, player), 0.0f);
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertEquals(WantedRecord.NONE, WantedLevels.of(player), "A snowball");
          final ArrowEntity arrow =
              new ArrowEntity(player.getWorld(), player, new ItemStack(Items.ARROW), null);
          villager.timeUntilRegen = 0;
          villager.damage(player.getDamageSources().arrow(arrow, player), 1.0f);
          context.waitAndRun(
              SETTLE_TICKS,
              () -> {
                context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "An arrow");
                ConnectedTestPlayer.finish(context, player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void armourThatStingsBackIsNoCrime(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    player.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
    final VillagerEntity onlooker = alertedOnlooker(context, player);
    final VillagerEntity stung = villager(context);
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
                ConnectedTestPlayer.finish(context, player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aVictimWhoBurnsToDeathWasKilled(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    alertedOnlooker(context, player);
    final VillagerEntity victim = villager(context);
    strike(victim, player);
    victim.timeUntilRegen = 0;
    victim.damage(player.getDamageSources().onFire(), Float.MAX_VALUE);
    context.assertTrue(victim.isDead(), "The fire killed him");
    context.waitAndRun(
        SETTLE_TICKS,
        () -> {
          context.assertEquals(WantedRecord.SHUNNED, WantedLevels.of(player), "A killing");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aBlastThatHurtsAVillagerAlertsWhoeverSeesTheThrower(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final VillagerEntity onlooker = villager(context);
    onlooker.setHeadYaw(FACING_THE_PLAYER);
    villager(context).damage(player.getDamageSources().explosion(null, player), 1.0f);
    context.assertTrue(HeistWatchers.alertedTo(onlooker, player), "The onlooker is alerted");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aDiscountedTradeStillCostsHalfAsMuchAgain(final TestContext context) {
    final TradeOfferList offers = farmer(context).getOffers();
    offers.getFirst().setSpecialPrice(-20);
    WantedPrices.raise(offers);
    context.assertEquals(
        2, offers.getFirst().getDisplayedFirstBuyItem().getCount(), "One emerald becomes two");
    final TradeOffer sought =
        new TradeOffer(
            new TradedItem(Items.EMERALD, 20),
            Optional.empty(),
            new ItemStack(Items.BREAD),
            0,
            9,
            1,
            1.0f,
            3);
    sought.setSpecialPrice(-43);
    offers.set(0, sought);
    context.assertEquals(37, sought.getDisplayedFirstBuyItem().getCount(), "In high demand");
    WantedPrices.raise(offers);
    context.assertEquals(56, sought.getDisplayedFirstBuyItem().getCount(), "Half as much again");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = CLOCK_BATCH, tickLimit = 40)
  public void aLevelFallsWithTimeAndTwiceAsFastInHiding(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final MinecraftServer server = player.getServer();
    final VillagerEntity witness = villager(context);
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
    final VillagerEntity witness = villager(context);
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
    final VillagerEntity witness = villager(context);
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

  private static void strike(final VillagerEntity villager, final ServerPlayerEntity player) {
    villager.damage(player.getDamageSources().playerAttack(player), 1.0f);
  }

  private static CountingOrderEntity member(final ServerPlayerEntity player, final UUID id) {
    return (CountingOrderEntity) player.getServerWorld().getEntity(id);
  }
}
