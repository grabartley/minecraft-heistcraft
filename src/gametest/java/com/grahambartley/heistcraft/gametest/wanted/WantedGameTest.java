package com.grahambartley.heistcraft.gametest.wanted;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.CrimeReports;
import com.grahambartley.heistcraft.awareness.GolemGrudgeGoal;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.fence.FenceNotice;
import com.grahambartley.heistcraft.fence.Fences;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import com.grahambartley.heistcraft.wanted.bounty.BountyParties;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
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
  private static final int PARTY_LIMIT = 400;

  private static ServerPlayerEntity player(final TestContext context) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
  }

  private static VillagerEntity villager(final TestContext context) {
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, RIGHT);
    villager.setAiDisabled(true);
    return villager;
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

  private static void wearing(
      final ServerPlayerEntity player, final EquipmentSlot slot, final ItemStack stack) {
    player.equipStack(slot, stack);
    player.playerTick();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aWitnessedCrimeRaisesPricesAndAKillingEndsTrade(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final VillagerEntity farmer = farmer(context);
    sees(farmer, player, Crime.FIGHTING);
    context.assertEquals(WantedRecord.KNOWN, WantedLevels.of(player), "A seen crime");
    farmer.interactMob(player, Hand.MAIN_HAND);
    context.assertTrue(farmer.getCustomer() == player, "He still trades");
    context.assertEquals(
        15,
        farmer.getOffers().getFirst().getDisplayedFirstBuyItem().getCount(),
        "He charges half as much again");
    player.closeHandledScreen();
    sees(farmer, player, Crime.KILLING);
    context.assertEquals(WantedRecord.SHUNNED, WantedLevels.of(player), "A seen killing");
    farmer.interactMob(player, Hand.MAIN_HAND);
    context.assertTrue(farmer.getCustomer() == null, "He will not trade");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aHeistMaskHidesWhoDidIt(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    player.equipStack(EquipmentSlot.HEAD, new ItemStack(HeistGear.heistMask()));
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
  public void aFailsafeMarksThoseInTheWard(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity outside = player(context);
    final ServerPlayerEntity inside =
        ConnectedTestPlayer.join(context, "wanted-inside")
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    VaultEvents.FAILSAFE_STARTED.invoker().onSiteChanged(context.getWorld(), rig.site());
    context.assertEquals(WantedRecord.HUNTED, WantedLevels.of(inside), "In the ward");
    context.assertEquals(WantedRecord.NONE, WantedLevels.of(outside), "Outside the ward");
    rig.finish(outside, inside);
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = PARTY_LIMIT + 40)
  public void aBountyPartyHuntsUntilTheLevelFalls(final TestContext context) {
    final ServerPlayerEntity player = player(context);
    final VillagerEntity witness = villager(context);
    sees(witness, player, Crime.KILLING);
    sees(witness, player, Crime.KILLING);
    context.assertEquals(WantedRecord.HUNTED, WantedLevels.of(player), "Two killings");
    TestWaits.when(
        context,
        PARTY_LIMIT,
        () -> BountyParties.send(player),
        "A party should find ground once the land around is loaded",
        () -> huntedThenLeftAlone(context, player));
  }

  private static void huntedThenLeftAlone(
      final TestContext context, final ServerPlayerEntity player) {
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
      final double away = Math.hypot(member.getX() - player.getX(), member.getZ() - player.getZ());
      context.assertTrue(away > 62.0 && away < 98.0, "Spawned " + away + " blocks away");
      context.assertTrue(HeistWatchers.alertedTo(member, player), "He knows who he is after");
    }
    WantedLevels.lower(player);
    BountyParties.second(player.getServer());
    context.assertFalse(records.isHunting(party.id()), "The hunt is off");
    context.assertTrue(members.stream().allMatch(Entity::isRemoved), "The party is gone");
    ConnectedTestPlayer.finish(context, player);
  }

  private static CountingOrderEntity member(final ServerPlayerEntity player, final UUID id) {
    return (CountingOrderEntity) player.getServerWorld().getEntity(id);
  }
}
