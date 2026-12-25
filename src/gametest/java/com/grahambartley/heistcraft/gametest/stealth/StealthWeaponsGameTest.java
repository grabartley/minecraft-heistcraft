package com.grahambartley.heistcraft.gametest.stealth;

import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.ATTACKER;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.BACK_TURNED;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.FACING_THE_ATTACKER;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.ROOMY_HEALTH;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.STRUGGLE_TICKS;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.SWING_READY;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.VICTIM;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.attacker;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.knives;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.landed;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.lying;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.pullWire;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.roomy;
import static com.grahambartley.heistcraft.gametest.stealth.StealthTestSupport.turn;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.CrimeLog;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.awareness.Onlookers;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.WaterTank;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import com.grahambartley.heistcraft.stealth.ThrowingKnifeEntity;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkSensorBlock;
import net.minecraft.block.enums.SculkSensorPhase;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class StealthWeaponsGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "stealth";
  private static final String SILENCE_BATCH = "stealth-silence";
  private static final BlockPos SENSOR = new BlockPos(6, 1, 3);
  private static final BlockPos WALL = new BlockPos(4, 2, 5);
  private static final int FORGOTTEN_TICKS = 101;
  private static final int KNIFE_FLIGHT = 5;
  private static final double KNIFE_RANGE = 20.0;

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aCoshFromBehindKnocksACowOutForTwoMinutes(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final CowEntity cow = roomy(context, EntityType.COW, BACK_TURNED);
    context.runAtTick(
        SWING_READY,
        () -> {
          attacker.attack(cow);
          context.assertEquals(Stuns.knockedOutFor(cow), 2400L, "ticks the cow stays out");
          context.assertEquals(cow.getHealth(), ROOMY_HEALTH, "the cow's health");
          context.assertEquals(attacker.getMainHandStack().getDamage(), 1, "wear on the cosh");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200)
  public void aCowThatSawTheAttackerTakesThreeUntilItForgets(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final CowEntity cow = roomy(context, EntityType.COW, FACING_THE_ATTACKER);
    context.runAtTick(SWING_READY, () -> turn(cow, BACK_TURNED));
    context.runAtTick(
        SWING_READY + 1,
        () -> {
          attacker.attack(cow);
          context.assertFalse(Stuns.isOut(cow), "A cow that just saw the player stays up");
          context.assertEquals(cow.getHealth(), ROOMY_HEALTH - 3.0f, "health after an aware blow");
          turn(cow, BACK_TURNED);
        });
    context.runAtTick(
        SWING_READY + 1 + FORGOTTEN_TICKS,
        () -> {
          turn(cow, BACK_TURNED);
          attacker.attack(cow);
          context.assertTrue(Stuns.isKnockedOut(cow), "Five seconds later the cow has forgotten");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void anAlertedWatcherIsNeverUnaware(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final TurnkeyEntity guard = roomy(context, VaultEnemies.TURNKEY, BACK_TURNED);
    context.runAtTick(
        SWING_READY,
        () -> {
          HeistWatchers.alert(guard, attacker);
          attacker.attack(guard);
          context.assertFalse(Stuns.isOut(guard), "An alerted guard stays up");
          HeistWatchers.forget(guard);
          turn(guard, BACK_TURNED);
          attacker.attack(guard);
          context.assertTrue(Stuns.isKnockedOut(guard), "A guard not yet alerted goes down");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  private static void throwKnifeAtACow(
      final TestContext context, final float yaw, final float damage) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    final CowEntity cow = roomy(context, EntityType.COW, yaw);
    context.runAtTick(
        SWING_READY,
        () -> {
          FirearmTestSupport.lookAt(attacker, cow, FirearmTestSupport.BODY);
          attacker.getMainHandStack().use(context.getWorld(), attacker, Hand.MAIN_HAND);
          context.assertTrue(attacker.getMainHandStack().isEmpty(), "The knife left the hand");
          TestWaits.when(
              context,
              KNIFE_FLIGHT,
              () -> cow.getHealth() < ROOMY_HEALTH,
              "The knife should hit the cow",
              () -> {
                context.assertEquals(cow.getHealth(), ROOMY_HEALTH - damage, "the cow's health");
                context.assertEquals(
                    lying(context, StealthWeapons.throwingKnife()), 1, "knives to pick back up");
                context.assertEquals(knives(context).size(), 0, "knives still in the air");
                ConnectedTestPlayer.finish(context, attacker);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aThrownKnifeDealsTwelveToAnUnawareCow(final TestContext context) {
    throwKnifeAtACow(context, BACK_TURNED, 12.0f);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aThrownKnifeDealsSixToACowThatSeesItComing(final TestContext context) {
    throwKnifeAtACow(context, FACING_THE_ATTACKER, 6.0f);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 200, skyAccess = true)
  public void aKnifeFliesTwentyBlocksThenDropsAndIsPickedBackUp(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    attacker.setPitch(-90.0f);
    attacker.getMainHandStack().use(context.getWorld(), attacker, Hand.MAIN_HAND);
    final ThrowingKnifeEntity knife = knives(context).getFirst();
    final double thrownFrom = knife.getY();
    TestWaits.when(
        context,
        20,
        knife::spent,
        "The knife should run out of range",
        () -> {
          context.assertTrue(
              Math.abs(knife.getY() - thrownFrom - KNIFE_RANGE) < 0.01,
              "A knife should fly 20 blocks, not " + (knife.getY() - thrownFrom));
          TestWaits.when(
              context,
              170,
              () -> attacker.getMainHandStack().isOf(StealthWeapons.throwingKnife()),
              "The knife should fall back to the ground and be picked up",
              () -> {
                context.assertTrue(
                    knife.isRemoved(), "A knife picked up is no longer in the world");
                context.assertEquals(
                    attacker.getMainHandStack().getCount(), 1, "knives in the hand");
                context.assertEquals(
                    lying(context, StealthWeapons.throwingKnife()),
                    0,
                    "spare knives on the ground");
                ConnectedTestPlayer.finish(context, attacker);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aKnifeSlowedByWaterSinksAndIsPickedBackUp(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    attacker.getMainHandStack().use(context.getWorld(), attacker, Hand.MAIN_HAND);
    final ThrowingKnifeEntity knife = knives(context).getFirst();
    WaterTank.sendThrough(context, knife);
    TestWaits.when(
        context,
        40,
        knife::stuck,
        "The knife should sink and stick in the bottom",
        () -> {
          context.assertTrue(knife.spent(), "A knife slowed by water hurts nobody");
          knife.onPlayerCollision(attacker);
          context.assertEquals(
              attacker.getInventory().count(StealthWeapons.throwingKnife()), 1, "knives in hand");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aFibreWireKillsAnUnawareGuardInFortyTicksWithoutHeat(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final CountingOrderEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, ATTACKER.south());
    guard.stationAt(rig.site(), context.getAbsolutePos(ATTACKER.south()));
    guard.setAiDisabled(true);
    turn(guard, BACK_TURNED);
    context.runAtTick(
        1,
        () -> {
          turn(guard, BACK_TURNED);
          pullWire(attacker, guard);
          context.assertTrue(
              CrimeLog.shared()
                  .players(Onlookers.ORDER, context.getWorld().getServer().getTicks())
                  .contains(attacker.getUuid()),
              "The struggle is a crime: " + Crime.FIGHTING);
          context.assertTrue(guard.isAlive(), "The struggle takes time");
          TestWaits.when(
              context,
              STRUGGLE_TICKS + 1,
              () -> !guard.isAlive(),
              "The guard should die once the wire has been held for 40 ticks",
              () -> {
                context.assertEquals(
                    attacker.getMainHandStack().getDamage(), 1, "wear on the wire");
                context.assertFalse(attacker.isUsingItem(), "The wire comes loose after the kill");
                context.assertEquals(rig.site().run().heat(), 0, "heat from a silent kill");
                rig.finish(attacker);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void lettingGoEarlySparesTheVictimAndTheWire(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final CowEntity cow = roomy(context, EntityType.COW, BACK_TURNED);
    pullWire(attacker, cow);
    context.assertTrue(attacker.isUsingItem(), "The wire is around the cow's neck");
    context.runAtTick(STRUGGLE_TICKS / 2, attacker::stopUsingItem);
    context.runAtTick(
        STRUGGLE_TICKS + 5,
        () -> {
          context.assertEquals(cow.getHealth(), ROOMY_HEALTH, "the cow's health");
          context.assertEquals(attacker.getMainHandStack().getDamage(), 0, "wear on the wire");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aGuardLetGoTurnsOnTheAttacker(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final CountingOrderEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, ATTACKER.south());
    guard.stationAt(rig.site(), context.getAbsolutePos(ATTACKER.south()));
    guard.setAiDisabled(true);
    context.runAtTick(
        1,
        () -> {
          turn(guard, BACK_TURNED);
          pullWire(attacker, guard);
          context.assertFalse(
              HeistWatchers.alertedTo(guard, attacker), "The guard has no idea who has him");
          attacker.stopUsingItem();
          context.assertTrue(
              HeistWatchers.alertedTo(guard, attacker), "A guard let go knows who did it");
          rig.finish(attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aSleepingVillagerLetGoIsNotCaughtAgainAtOnce(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, ATTACKER.south());
    villager.setAiDisabled(true);
    turn(villager, BACK_TURNED);
    villager.sleep(context.getAbsolutePos(ATTACKER.south()));
    pullWire(attacker, villager);
    context.assertTrue(attacker.isUsingItem(), "The wire is around the villager's neck");
    attacker.stopUsingItem();
    context.assertFalse(attacker.isUsingItem(), "The wire comes loose");
    pullWire(attacker, villager);
    context.assertFalse(attacker.isUsingItem(), "The villager knows who is behind it");
    ConnectedTestPlayer.finish(context, attacker);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aTotemSavesAMobFromTheWireAndItKnowsWhoDidIt(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.fibreWire());
    final CowEntity cow = roomy(context, EntityType.COW, BACK_TURNED);
    cow.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
    pullWire(attacker, cow);
    TestWaits.when(
        context,
        STRUGGLE_TICKS + 2,
        () -> cow.getOffHandStack().isEmpty(),
        "The wire should have used up the totem",
        () -> {
          context.assertTrue(cow.isAlive(), "The totem saves the cow");
          context.assertFalse(attacker.isUsingItem(), "The wire comes loose");
          turn(cow, BACK_TURNED);
          pullWire(attacker, cow);
          context.assertFalse(attacker.isUsingItem(), "The cow knows who is behind it");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aStuckKnifeIsLitFromOutsideTheWall(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    throwAtAWall(context, attacker);
    context.runAtTick(
        KNIFE_FLIGHT,
        () -> {
          final ThrowingKnifeEntity knife = knives(context).getFirst();
          context.assertTrue(knife.stuck(), "The knife stays in the wall");
          context.assertEquals(
              BlockPos.ofFloored(knife.getClientCameraPosVec(1.0f)),
              context.getAbsolutePos(WALL.north()),
              "where the knife takes its light from");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aKnifeLeavesABrokenBlockAsOneItem(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    throwAtAWall(context, attacker);
    context.runAtTick(
        KNIFE_FLIGHT,
        () -> {
          context.assertEquals(knives(context).size(), 1, "knives stuck in the wall");
          context.assertTrue(knives(context).getFirst().stuck(), "The knife stays in the wall");
          context.assertEquals(lying(context, StealthWeapons.throwingKnife()), 0, "loose knives");
          context.setBlockState(WALL, Blocks.AIR);
        });
    context.runAtTick(
        KNIFE_FLIGHT + 3,
        () -> {
          context.assertEquals(knives(context).size(), 0, "knives left in the air");
          context.assertEquals(lying(context, StealthWeapons.throwingKnife()), 1, "loose knives");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aCreativePlayersKnifeNeverBecomesAnItem(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    attacker.changeGameMode(GameMode.CREATIVE);
    throwAtAWall(context, attacker);
    context.runAtTick(
        KNIFE_FLIGHT,
        () -> {
          final ThrowingKnifeEntity knife = knives(context).getFirst();
          attacker.changeGameMode(GameMode.SURVIVAL);
          attacker.getInventory().clear();
          knife.onPlayerCollision(attacker);
          context.assertTrue(attacker.getInventory().isEmpty(), "Nobody can pocket the knife");
          context.setBlockState(WALL, Blocks.AIR);
        });
    context.runAtTick(
        KNIFE_FLIGHT + 3,
        () -> {
          context.assertEquals(knives(context).size(), 0, "knives left in the air");
          context.assertEquals(lying(context, StealthWeapons.throwingKnife()), 0, "loose knives");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  private static void throwAtAWall(final TestContext context, final ServerPlayerEntity attacker) {
    context.setBlockState(WALL, Blocks.STONE);
    attacker.setYaw(BACK_TURNED);
    attacker.setPitch(0.0f);
    attacker.getMainHandStack().use(context.getWorld(), attacker, Hand.MAIN_HAND);
  }

  private static void fillPockets(final ServerPlayerEntity player) {
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      player.getInventory().setStack(slot, new ItemStack(Items.STONE, 64));
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aSleepDartPutsAMobToSleepForAMinuteUnharmed(final TestContext context) {
    final ServerPlayerEntity shooter = FirearmTestSupport.shooter(context);
    final CowEntity cow = roomy(context, EntityType.COW, FACING_THE_ATTACKER);
    FirearmTestSupport.fireAt(
        context,
        shooter,
        FirearmTestSupport.loaded(Firearm.TRANQUILLISER_PISTOL),
        cow,
        FirearmTestSupport.BODY);
    final long fired = context.getWorld().getTime();
    TestWaits.when(
        context,
        FirearmTestSupport.FLIGHT_TICKS,
        () -> Stuns.isAsleep(cow),
        "The dart should put the cow to sleep",
        () -> {
          final long since = context.getWorld().getTime() - fired;
          context.assertTrue(
              Stuns.asleepFor(cow) >= 1200 - since && Stuns.asleepFor(cow) <= 1200,
              "A dart should bring 1200 ticks of sleep, not " + Stuns.asleepFor(cow));
          context.assertEquals(cow.getHealth(), ROOMY_HEALTH, "the cow's health");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aBossTakesDamageButIsNeverSubdued(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final WardenEntity warden = roomy(context, EntityType.WARDEN, BACK_TURNED);
    context.runAtTick(
        SWING_READY,
        () -> {
          attacker.attack(warden);
          context.assertFalse(Stuns.isOut(warden), "A cosh never knocks a boss out");
          context.assertEquals(warden.getHealth(), ROOMY_HEALTH - 3.0f, "the boss's health");
          attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(StealthWeapons.fibreWire()));
          turn(warden, BACK_TURNED);
          pullWire(attacker, warden);
          context.assertFalse(attacker.isUsingItem(), "A wire never catches a boss");
          FirearmTestSupport.fireAt(
              context,
              attacker,
              FirearmTestSupport.loaded(Firearm.TRANQUILLISER_PISTOL),
              warden,
              FirearmTestSupport.BODY);
        });
    context.runAtTick(
        SWING_READY + FirearmTestSupport.FLIGHT_TICKS,
        () -> {
          context.assertFalse(Stuns.isOut(warden), "A dart never puts a boss to sleep");
          ConnectedTestPlayer.finish(context, attacker);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = SILENCE_BATCH, tickLimit = 160)
  public void nothingHearsAKnifeADartOrAWire(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.throwingKnife());
    final CowEntity cow = roomy(context, EntityType.COW, BACK_TURNED);
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    final int loudTick = 45 + STRUGGLE_TICKS + 30;
    for (int tick = 0; tick < loudTick; tick++) {
      context.runAtTick(
          tick, () -> context.assertTrue(quiet(context), "A sculk sensor heard a silent weapon"));
    }
    context.runAtTick(
        5,
        () -> {
          FirearmTestSupport.lookAt(attacker, cow, FirearmTestSupport.BODY);
          attacker.getMainHandStack().use(context.getWorld(), attacker, Hand.MAIN_HAND);
          attacker.getInventory().clear();
          fillPockets(attacker);
        });
    context.runAtTick(
        25,
        () -> {
          context.assertTrue(cow.getHealth() < ROOMY_HEALTH, "The knife should have landed");
          FirearmTestSupport.fireAt(
              context,
              attacker,
              FirearmTestSupport.loaded(Firearm.TRANQUILLISER_PISTOL),
              cow,
              FirearmTestSupport.BODY);
        });
    context.runAtTick(
        45,
        () -> {
          context.assertTrue(Stuns.isAsleep(cow), "The dart should have landed");
          attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(StealthWeapons.fibreWire()));
          turn(cow, BACK_TURNED);
          pullWire(attacker, cow);
        });
    context.runAtTick(
        loudTick,
        () -> {
          context.assertTrue(quiet(context), "A sculk sensor heard a silent weapon");
          context.assertFalse(cow.isAlive(), "The wire should have killed the cow");
          context.assertEquals(
              landed(context, StealthWeapons.throwingKnife()), 1, "knives on the floor");
          context.assertTrue(
              landed(context, Items.BEEF) > 0, "The cow's beef should be on the floor");
          final CowEntity loud = context.spawnEntity(EntityType.COW, VICTIM);
          loud.setAiDisabled(true);
          loud.damage(context.getWorld().getDamageSources().generic(), 1.0f);
          TestWaits.when(
              context,
              20,
              () -> !quiet(context),
              "The sensor should hear an ordinary blow",
              () -> ConnectedTestPlayer.finish(context, attacker));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = SILENCE_BATCH, tickLimit = 60)
  public void nothingHearsACoshThatFailsToKnockOut(final TestContext context) {
    final ServerPlayerEntity attacker = attacker(context, StealthWeapons.cosh());
    final CowEntity cow = roomy(context, EntityType.COW, FACING_THE_ATTACKER);
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    context.runAtTick(
        SWING_READY,
        () -> {
          attacker.attack(cow);
          context.assertEquals(cow.getHealth(), ROOMY_HEALTH - 3.0f, "health after an aware blow");
        });
    for (int tick = SWING_READY; tick < SWING_READY + 20; tick++) {
      context.runAtTick(
          tick, () -> context.assertTrue(quiet(context), "A sculk sensor heard the cosh"));
    }
    context.runAtTick(
        SWING_READY + 20,
        () -> {
          attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STICK));
          attacker.attack(cow);
          TestWaits.when(
              context,
              20,
              () -> !quiet(context),
              "The sensor should hear a blow from a stick",
              () -> ConnectedTestPlayer.finish(context, attacker));
        });
  }

  private static boolean quiet(final TestContext context) {
    return SculkSensorBlock.getPhase(context.getBlockState(SENSOR)) == SculkSensorPhase.INACTIVE;
  }
}
