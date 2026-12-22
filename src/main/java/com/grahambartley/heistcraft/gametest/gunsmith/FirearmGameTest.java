package com.grahambartley.heistcraft.gametest.gunsmith;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.guns.data.GunDefinitions;
import com.grahambartley.shared.guns.data.GunOverrides;
import com.grahambartley.shared.guns.data.GunStat;
import com.grahambartley.shared.guns.fire.Gunfire;
import com.grahambartley.shared.guns.state.GunComponents;
import com.grahambartley.shared.guns.state.GunState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class FirearmGameTest implements FabricGameTest {

  private static final String TEMPLATE = "heistcraft:frame_pad";
  private static final String BATCH = "firearm-damage";
  private static final String DOUBLED_BATCH = "firearm-doubled-gun-damage";
  private static final String MEND_BATCH = "firearm-mending";
  private static final String PVP_ON_BATCH = "firearm-pvp-on";
  private static final String PVP_OFF_BATCH = "firearm-pvp-off";
  private static final BlockPos SHOOTER = new BlockPos(4, 1, 1);
  private static final BlockPos TARGET = new BlockPos(4, 1, 3);
  private static final float ROOMY_HEALTH = 1000.0F;
  private static final int FLIGHT_TICKS = 5;
  private static final int TICK_LIMIT = 40;
  private static final double BODY = 0.5;
  private static final double HEAD = 0.9;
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

  private static double statedDamage(final Firearm gun) {
    return switch (gun) {
      case SERVICE_PISTOL -> 6.0;
      case POCKET_PISTOL -> 7.0;
      case REVOLVER -> 10.0;
      case PUMP_SHOTGUN -> 8 * 2.5;
      case SUBMACHINE_GUN -> 3.0;
      case CARBINE -> 8.0;
      case MARKSMAN_RIFLE -> 18.0;
    };
  }

  private static GunOverrides previous = GunOverrides.NONE;
  private static int previousGunDamage = HeistCraftConfig.DEFAULT.guns().gunDamage();

  private static GunOverrides steady() {
    GunOverrides steady = GunOverrides.NONE;
    for (final Firearm gun : Firearm.values()) {
      steady = steady.with(Gunsmithing.id(gun.id()), GunStat.AIMED_SPREAD, 0.0);
      steady = steady.with(Gunsmithing.id(gun.id()), GunStat.HIP_SPREAD, 0.0);
      steady = steady.with(Gunsmithing.id(gun.id()), GunStat.MOVING_SPREAD, 0.0);
    }
    return steady;
  }

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    previous = GunDefinitions.overrides();
    GunDefinitions.overrides(steady());
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    GunDefinitions.overrides(previous);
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

  private static ItemStack loaded(final Firearm gun) {
    final Round round =
        Round.of(gun.rounds()).stream().filter(Round::standard).findFirst().orElseThrow();
    final ItemStack stack = new ItemStack(Gunsmithing.gun(gun));
    GunComponents.set(stack, GunState.EMPTY.withChamber(new ItemStack(Gunsmithing.round(round))));
    return stack;
  }

  private static ServerPlayerEntity shooter(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(Vec3d.ofBottomCenter(SHOOTER));
    player.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    return player;
  }

  private static MobEntity facingAway(
      final TestContext context, final EntityType<? extends MobEntity> type) {
    final MobEntity target = context.spawnEntity(type, TARGET);
    target.setAiDisabled(true);
    target.refreshPositionAndAngles(target.getX(), target.getY(), target.getZ(), 0.0F, 0.0F);
    target.setBodyYaw(0.0F);
    target.setHeadYaw(0.0F);
    return target;
  }

  private static MobEntity roomy(
      final TestContext context, final EntityType<? extends MobEntity> type) {
    final MobEntity target = facingAway(context, type);
    target.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(ROOMY_HEALTH);
    target.setHealth(ROOMY_HEALTH);
    return target;
  }

  private static void fireAt(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Firearm gun,
      final MobEntity target,
      final double height) {
    final Box body = target.getBoundingBox();
    shooter.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        new Vec3d(body.getCenter().x, body.minY + body.getLengthY() * height, body.minZ));
    final ItemStack stack = loaded(gun);
    shooter.setStackInHand(Hand.MAIN_HAND, stack);
    context.assertEquals(
        Gunfire.fire(context.getWorld(), shooter, Hand.MAIN_HAND, stack, 0.0F, null),
        Gunfire.Outcome.FIRED,
        "the outcome of a clean loaded shot from the " + gun.id());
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
    context.runAtTick(1, () -> fireAt(context, shooter, gun, target, height));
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

  private static String plain(final Firearm gun) {
    return gun.id().replace("_", "");
  }

  @CustomTestProvider
  public Collection<TestFunction> everyGunHitsTheCountingOrderForItsStatedDamage() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final Firearm gun : Firearm.values()) {
      for (final Target stated : COUNTING_ORDER) {
        tests.add(
            test(
                BATCH,
                plain(gun) + "hitsa" + stated.name(),
                context -> {
                  final MobEntity target = roomy(context, stated.type());
                  context.assertEquals(
                      target.getArmor(), stated.armour(), "the armour of the " + stated.name());
                  context.assertEquals(
                      target.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS),
                      stated.toughness(),
                      "the armour toughness of the " + stated.name());
                  checkBlow(context, gun, target, BODY, statedDamage(gun));
                }));
      }
    }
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
            fireAt(context, shooter, Firearm.SERVICE_PISTOL, target, shots[fired]);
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

  private static boolean previousPvp = true;

  private static void setPvp(final ServerWorld world, final boolean pvp) {
    previousPvp = world.getServer().isPvpEnabled();
    world.getServer().setPvpEnabled(pvp);
  }

  @BeforeBatch(batchId = PVP_ON_BATCH)
  public void pvpOn(final ServerWorld world) {
    holdSteady(world);
    setPvp(world, true);
  }

  @AfterBatch(batchId = PVP_ON_BATCH)
  public void pvpOnDone(final ServerWorld world) {
    world.getServer().setPvpEnabled(previousPvp);
    letGo(world);
  }

  @BeforeBatch(batchId = PVP_OFF_BATCH)
  public void pvpOff(final ServerWorld world) {
    holdSteady(world);
    setPvp(world, false);
  }

  @AfterBatch(batchId = PVP_OFF_BATCH)
  public void pvpOffDone(final ServerWorld world) {
    world.getServer().setPvpEnabled(previousPvp);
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
        ready,
        () -> {
          final Box body = target.getBoundingBox();
          shooter.lookAt(
              EntityAnchorArgumentType.EntityAnchor.EYES,
              new Vec3d(body.getCenter().x, body.minY + body.getLengthY() * BODY, body.minZ));
          final ItemStack stack = loaded(Firearm.SERVICE_PISTOL);
          shooter.setStackInHand(Hand.MAIN_HAND, stack);
          context.assertEquals(
              Gunfire.fire(context.getWorld(), shooter, Hand.MAIN_HAND, stack, 0.0F, null),
              Gunfire.Outcome.FIRED,
              "the outcome of a clean loaded shot at a player");
        });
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

  @CustomTestProvider
  public Collection<TestFunction> everyGunIsMendedAtTheAnvil() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final Firearm gun : Firearm.values()) {
      tests.add(
          test(
              MEND_BATCH,
              plain(gun) + "ismendedwithironingots",
              context -> {
                final ItemStack mended =
                    anvil(context, worn(gun), new ItemStack(Items.IRON_INGOT, 4));
                context.assertTrue(
                    mended.isOf(Gunsmithing.gun(gun)) && mended.getDamage() < worn(gun).getDamage(),
                    "iron ingots mend the " + gun.id() + ": " + mended);
                context.assertTrue(
                    anvil(context, worn(gun), new ItemStack(Items.GOLD_INGOT, 4)).isEmpty(),
                    "gold ingots do not mend the " + gun.id());
                context.complete();
              }));
      tests.add(
          test(
              MEND_BATCH,
              plain(gun) + "combineswithanother",
              context -> {
                final ItemStack combined = anvil(context, worn(gun), worn(gun));
                context.assertTrue(
                    combined.isOf(Gunsmithing.gun(gun))
                        && combined.getDamage() < worn(gun).getDamage(),
                    "two worn " + gun.id() + "s combine into one less worn: " + combined);
                context.complete();
              }));
    }
    return tests;
  }
}
