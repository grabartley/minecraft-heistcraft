package com.grahambartley.heistcraft.gametest.gunsmith;

import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.BODY;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.FLIGHT_TICKS;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.HEAD;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.ROOMY_HEALTH;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.TARGET;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.TEMPLATE;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.facingAway;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.fireAt;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.loaded;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.restorePvp;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.roomy;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.setPvp;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.shooter;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;

public final class FirearmGameTest implements FabricGameTest {

  private static final String BATCH = "firearm-damage";
  private static final String DOUBLED_BATCH = "firearm-doubled-gun-damage";
  private static final String MEND_BATCH = "firearm-mending";
  private static final String RELOAD_BATCH = "firearm-reload";
  private static final String PVP_ON_BATCH = "firearm-pvp-on";
  private static final String PVP_OFF_BATCH = "firearm-pvp-off";
  private static final int TICK_LIMIT = 40;
  private static final int RELOAD_TICK_LIMIT = 100;
  private static final int DOUBLED = 200;
  private static final int BAILIFF_PISTOL_SHOTS = 15;
  private static final int JOIN_PROTECTION_TICKS = 60;
  private static final int PLAYER_TICK_LIMIT = JOIN_PROTECTION_TICKS + TICK_LIMIT;

  private record Target(
      String name, EntityType<? extends MobEntity> type, int armour, double toughness) {}

  private static final List<Target> COUNTING_ORDER =
      List.of(
          new Target("clerk", VaultEnemies.CLERK, 0, 0.0),
          new Target("turnkey", VaultEnemies.TURNKEY, 2, 0.0),
          new Target("bailiff", VaultEnemies.BAILIFF, 14, 4.0));

  private static int previousGunDamage = HeistCraftConfig.DEFAULT.guns().gunDamage();

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  @BeforeBatch(batchId = DOUBLED_BATCH)
  public void doubleGunDamage(final ServerWorld world) {
    holdSteady(world);
    previousGunDamage = ServerConfigHolder.current().guns().gunDamage();
    setGunDamage(DOUBLED);
  }

  @AfterBatch(batchId = DOUBLED_BATCH)
  public void restoreGunDamage(final ServerWorld world) {
    setGunDamage(previousGunDamage);
    letGo(world);
  }

  private static void setGunDamage(final int percent) {
    final HeistCraftConfig now = ServerConfigHolder.current();
    ServerConfigHolder.service()
        .orElseThrow()
        .update(now.withGuns(now.guns().withGunDamage(percent)));
  }

  private static float afterArmour(final MobEntity target, final double blow) {
    return DamageUtil.getDamageLeft(
        target,
        MathHelper.ceil(blow),
        target.getDamageSources().generic(),
        (float) target.getArmor(),
        (float) target.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS));
  }

  private static void checkBlow(
      final TestContext context,
      final Firearm gun,
      final MobEntity target,
      final double height,
      final double blow) {
    final ServerPlayerEntity shooter = shooter(context);
    context.runAtTick(1, () -> fireAt(context, shooter, loaded(gun), target, height));
    context.runAtTick(
        1 + FLIGHT_TICKS,
        () -> {
          context.assertEquals(
              target.getHealth(),
              ROOMY_HEALTH - afterArmour(target, blow),
              "the health left after the "
                  + gun.id()
                  + " hits the "
                  + target.getType().getUntranslatedName());
          context.complete();
        });
  }

  private static TestFunction test(
      final String batch, final String name, final Consumer<TestContext> body) {
    return new TestFunction(batch, "firearmgametest." + name, TEMPLATE, TICK_LIMIT, 0L, true, body);
  }

  @CustomTestProvider
  public Collection<TestFunction> aShotDealsItsStatedDamageThroughAnyArmour() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final Target stated : COUNTING_ORDER) {
      tests.add(
          test(
              BATCH,
              "servicepistolhitsa" + stated.name(),
              context -> {
                final MobEntity target = roomy(context, stated.type());
                context.assertEquals(
                    target.getArmor(), stated.armour(), "the armour of the " + stated.name());
                context.assertEquals(
                    target.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS),
                    stated.toughness(),
                    "the armour toughness of the " + stated.name());
                checkBlow(context, Firearm.SERVICE_PISTOL, target, BODY, 6.0);
              }));
    }
    tests.add(
        test(
            BATCH,
            "pumpshotgunhitsaclerkwitheverypellet",
            context ->
                checkBlow(
                    context,
                    Firearm.PUMP_SHOTGUN,
                    roomy(context, VaultEnemies.CLERK),
                    BODY,
                    8 * 2.5)));
    return tests;
  }

  @CustomTestProvider
  public Collection<TestFunction> headShotsDealTheGunsHeadDamage() {
    return List.of(
        test(
            BATCH,
            "aservicepistolheadshotdealsoneandahalftimes",
            context ->
                checkBlow(
                    context,
                    Firearm.SERVICE_PISTOL,
                    roomy(context, VaultEnemies.CLERK),
                    HEAD,
                    6.0 * 1.5)),
        test(
            BATCH,
            "amarksmanrifleheadshotdealstwice",
            context ->
                checkBlow(
                    context,
                    Firearm.MARKSMAN_RIFLE,
                    roomy(context, VaultEnemies.CLERK),
                    HEAD,
                    18.0 * 2.0)));
  }

  @GameTest(templateName = TEMPLATE, batchId = DOUBLED_BATCH, tickLimit = TICK_LIMIT)
  public void doubledGunDamageDoublesEveryShot(final TestContext context) {
    checkBlow(
        context,
        Firearm.SERVICE_PISTOL,
        roomy(context, VaultEnemies.CLERK),
        BODY,
        6.0 * DOUBLED / 100.0);
  }

  private static void dropsAfter(
      final TestContext context, final EntityType<? extends MobEntity> type, final double[] shots) {
    final ServerPlayerEntity shooter = shooter(context);
    final MobEntity target = facingAway(context, type);
    final String name = type.getUntranslatedName();
    for (int shot = 0; shot < shots.length; shot++) {
      final int fired = shot;
      context.runAtTick(
          1 + (long) shot * FLIGHT_TICKS,
          () -> {
            context.assertTrue(
                target.isAlive(), "the " + name + " stands after " + fired + " shots");
            fireAt(context, shooter, loaded(Firearm.SERVICE_PISTOL), target, shots[fired]);
          });
    }
    context.runAtTick(
        1 + (long) shots.length * FLIGHT_TICKS,
        () -> {
          context.assertFalse(target.isAlive(), "the " + name + " drops on the last shot");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aServicePistolDropsAClerkInTwoBodyShots(final TestContext context) {
    dropsAfter(context, VaultEnemies.CLERK, new double[] {BODY, BODY});
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aServicePistolDropsABellringerInAHeadshotAndTwoBodyShots(final TestContext context) {
    dropsAfter(context, VaultEnemies.BELLRINGER, new double[] {HEAD, BODY, BODY});
  }

  @GameTest(
      templateName = TEMPLATE,
      batchId = BATCH,
      tickLimit = TICK_LIMIT + BAILIFF_PISTOL_SHOTS * FLIGHT_TICKS)
  public void aServicePistolDropsABailiffInFifteenBodyShots(final TestContext context) {
    final double[] shots = new double[BAILIFF_PISTOL_SHOTS];
    Arrays.fill(shots, BODY);
    dropsAfter(context, VaultEnemies.BAILIFF, shots);
  }

  @BeforeBatch(batchId = PVP_ON_BATCH)
  public void pvpOn(final ServerWorld world) {
    holdSteady(world);
    setPvp(world, true);
  }

  @AfterBatch(batchId = PVP_ON_BATCH)
  public void pvpOnDone(final ServerWorld world) {
    restorePvp(world);
    letGo(world);
  }

  @BeforeBatch(batchId = PVP_OFF_BATCH)
  public void pvpOff(final ServerWorld world) {
    holdSteady(world);
    setPvp(world, false);
  }

  @AfterBatch(batchId = PVP_OFF_BATCH)
  public void pvpOffDone(final ServerWorld world) {
    restorePvp(world);
    letGo(world);
  }

  private static void shootAPlayer(final TestContext context, final float expectedLoss) {
    final ServerPlayerEntity shooter = shooter(context);
    final ServerPlayerEntity target =
        ConnectedTestPlayer.join(context, "firearm-target")
            .standingAt(context, TARGET)
            .inSurvival()
            .player();
    context.runAtEveryTick(
        () -> {
          if (!target.isRemoved()) {
            target.playerTick();
          }
        });
    final long ready = JOIN_PROTECTION_TICKS + 2;
    context.runAtTick(
        ready, () -> fireAt(context, shooter, loaded(Firearm.SERVICE_PISTOL), target, BODY));
    context.runAtTick(
        ready + FLIGHT_TICKS,
        () -> {
          context.assertEquals(
              target.getHealth(), target.getMaxHealth() - expectedLoss, "the shot player's health");
          ConnectedTestPlayer.finish(context, target);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = PLAYER_TICK_LIMIT)
  public void aServicePistolHitsAPlayerWithPvpOn(final TestContext context) {
    shootAPlayer(context, 6.0F);
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_OFF_BATCH, tickLimit = PLAYER_TICK_LIMIT)
  public void aServicePistolLeavesAPlayerAloneWithPvpOff(final TestContext context) {
    shootAPlayer(context, 0.0F);
  }

  private static ItemStack worn(final Firearm gun) {
    final ItemStack stack = new ItemStack(Gunsmithing.gun(gun));
    stack.setDamage(stack.getMaxDamage() / 2);
    return stack;
  }

  private static ItemStack anvil(
      final TestContext context, final ItemStack left, final ItemStack right) {
    final AnvilScreenHandler anvil =
        new AnvilScreenHandler(
            0,
            shooter(context).getInventory(),
            ScreenHandlerContext.create(context.getWorld(), context.getAbsolutePos(TARGET)));
    anvil.getSlot(0).setStack(left);
    anvil.getSlot(1).setStack(right);
    anvil.updateResult();
    return anvil.getSlot(2).getStack();
  }

  @GameTest(templateName = TEMPLATE, batchId = MEND_BATCH, tickLimit = TICK_LIMIT)
  public void aWornGunIsMendedAtTheAnvil(final TestContext context) {
    final Firearm gun = Firearm.SERVICE_PISTOL;
    final int wear = worn(gun).getDamage();
    final ItemStack mended = anvil(context, worn(gun), new ItemStack(Items.IRON_INGOT, 4));
    context.assertTrue(
        mended.isOf(Gunsmithing.gun(gun)) && mended.getDamage() < wear,
        "iron ingots mend a gun: " + mended);
    context.assertTrue(
        anvil(context, worn(gun), new ItemStack(Items.GOLD_INGOT, 4)).isEmpty(),
        "gold ingots do not mend a gun");
    final ItemStack combined = anvil(context, worn(gun), worn(gun));
    context.assertTrue(
        combined.isOf(Gunsmithing.gun(gun)) && combined.getDamage() < wear,
        "two worn guns combine into one less worn: " + combined);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = RELOAD_BATCH, tickLimit = RELOAD_TICK_LIMIT)
  public void aServicePistolReloadsFromLooseRounds(final TestContext context) {
    final ServerPlayerEntity player = shooter(context);
    player.changeGameMode(GameMode.SURVIVAL);
    player.getInventory().clear();
    final Item round = Gunsmithing.round(Round.PISTOL);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL)));
    player.getInventory().insertStack(new ItemStack(round, 20));
    context.assertTrue(
        GunShooting.startReload(player, Hand.MAIN_HAND), "an empty pistol starts reloading");
    context.runAtEveryTick(player::playerTick);
    context.addInstantFinalTask(
        () -> {
          context.assertFalse(GunShooting.reloading(player), "the reload should be done");
          context.assertEquals(
              GunContents.of(player.getMainHandStack()).count(), 12, "the rounds in the pistol");
          context.assertEquals(player.getInventory().count(round), 8, "the loose rounds left");
        });
  }
}
