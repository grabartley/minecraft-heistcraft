package com.grahambartley.heistcraft.gametest.gunsmith;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.BODY;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.FLIGHT_TICKS;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.ROOMY_HEALTH;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.TARGET;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.TEMPLATE;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.fireAt;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.loaded;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.roomy;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.shooter;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.RoundKind;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;

public final class AmmoGameTest implements FabricGameTest {

  private static final String BATCH = "ammo-damage";
  private static final String PLAYER_BATCH = "ammo-rubber-player";
  private static final String CLEANING_BATCH = "ammo-gun-oil";
  private static final String JAMS_BATCH = "ammo-jam-settings";
  private static final double SUPPRESSED_SUBSONIC_HEARD_AT = 4.0;
  private static final int JOIN_PROTECTION_TICKS = 62;
  private static final int CLEANING_TICKS = 60;
  private static final int LIMIT = 120;
  private static final int TOO_HUNGRY_TO_HEAL = 10;
  private static final float BARELY_ALIVE = 1.25F;
  private static final double CLOSE = 1.0e-3;
  private static final double WHOLE = 1.0;
  private static final double QUARTER = 0.25;

  private static final Map<RoundKind, Map<Firearm, Double>> BODY_DAMAGE =
      Map.of(
          RoundKind.PISTOL,
          Map.of(
              Firearm.SERVICE_PISTOL, 6.0,
              Firearm.POCKET_PISTOL, 7.0,
              Firearm.REVOLVER, 10.0,
              Firearm.SUBMACHINE_GUN, 3.0,
              Firearm.LEDGER_GUN, 12.0),
          RoundKind.RIFLE,
          Map.of(Firearm.CARBINE, 8.0, Firearm.MARKSMAN_RIFLE, 18.0),
          RoundKind.SHELL,
          Map.of(Firearm.PUMP_SHOTGUN, 20.0));

  private static final Map<GunMod, List<Firearm>> SUPPRESSED_GUNS =
      Map.of(
          GunMod.SUPPRESSOR,
          List.of(
              Firearm.SERVICE_PISTOL,
              Firearm.SUBMACHINE_GUN,
              Firearm.CARBINE,
              Firearm.MARKSMAN_RIFLE),
          GunMod.HEAVY_SUPPRESSOR,
          List.of(Firearm.CARBINE, Firearm.MARKSMAN_RIFLE));

  private enum Target {
    CLERK(() -> VaultEnemies.CLERK),
    TURNKEY(() -> VaultEnemies.TURNKEY),
    BAILIFF(() -> VaultEnemies.BAILIFF);

    private final Supplier<EntityType<? extends MobEntity>> type;

    Target(final Supplier<EntityType<? extends MobEntity>> type) {
      this.type = type;
    }
  }

  private record Row(Round round, Target target, double damageShare, double armourShare) {

    private static Row of(final Round round, final Target target, final double damageShare) {
      return new Row(round, target, damageShare, WHOLE);
    }
  }

  private static final List<Row> ROWS =
      List.of(
          Row.of(Round.PISTOL, Target.CLERK, 1.0),
          Row.of(Round.RIFLE, Target.CLERK, 1.0),
          Row.of(Round.SHELL, Target.CLERK, 1.0),
          Row.of(Round.SUBSONIC_PISTOL, Target.CLERK, 0.8),
          Row.of(Round.SUBSONIC_RIFLE, Target.CLERK, 0.8),
          Row.of(Round.HOLLOW_POINT_PISTOL, Target.CLERK, 1.25),
          Row.of(Round.HOLLOW_POINT_RIFLE, Target.CLERK, 1.25),
          Row.of(Round.HOLLOW_POINT_PISTOL, Target.TURNKEY, 0.75),
          Row.of(Round.HOLLOW_POINT_RIFLE, Target.TURNKEY, 0.75),
          new Row(Round.ARMOUR_PIERCING_RIFLE, Target.BAILIFF, 1.0, QUARTER),
          Row.of(Round.RUBBER_PISTOL, Target.CLERK, 0.5),
          Row.of(Round.RUBBER_SHELL, Target.CLERK, 0.5),
          Row.of(Round.BREACHING_SHELL, Target.CLERK, 0.5),
          Row.of(Round.TRACER_RIFLE, Target.CLERK, 1.0),
          Row.of(Round.SILVER_PISTOL, Target.CLERK, 1.0),
          Row.of(Round.SILVER_RIFLE, Target.CLERK, 1.0),
          Row.of(Round.SILVER_SHELL, Target.CLERK, 1.0));

  private static TestSettings.Restore settings;

  @BeforeBatch(batchId = BATCH)
  public void holdSteady(final ServerWorld world) {
    FirearmTestSupport.holdSteady();
  }

  @AfterBatch(batchId = BATCH)
  public void letGo(final ServerWorld world) {
    FirearmTestSupport.letGo();
  }

  private static double afterArmour(final MobEntity target, final Row row, final double damage) {
    return DamageUtil.getDamageLeft(
        target,
        (float) (damage * row.damageShare()),
        target.getDamageSources().generic(),
        (float) Math.floor(target.getArmor() * row.armourShare()),
        (float)
            (target.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS)
                * row.armourShare()));
  }

  private static void shootEachGun(final TestContext context, final Row row) {
    final ServerPlayerEntity shooter = shooter(context);
    final MobEntity target = roomy(context, row.target().type.get());
    final List<Map.Entry<Firearm, Double>> guns =
        List.copyOf(BODY_DAMAGE.get(row.round().kind()).entrySet());
    context.waitAndRun(1, () -> shootNext(context, shooter, target, row, guns));
  }

  private static void shootNext(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final MobEntity target,
      final Row row,
      final List<Map.Entry<Firearm, Double>> guns) {
    if (guns.isEmpty()) {
      context.complete();
      return;
    }
    final Firearm gun = guns.getFirst().getKey();
    final double expected = afterArmour(target, row, guns.getFirst().getValue());
    target.setHealth(ROOMY_HEALTH);
    fireAt(context, shooter, loaded(gun, row.round()), target, BODY);
    context.waitAndRun(
        FLIGHT_TICKS,
        () -> {
          final double dealt = ROOMY_HEALTH - target.getHealth();
          context.assertTrue(
              Math.abs(dealt - expected) < CLOSE,
              "a %s from the %s should deal %s, not %s"
                  .formatted(row.round().id(), gun.id(), expected, dealt));
          shootNext(context, shooter, target, row, guns.subList(1, guns.size()));
        });
  }

  @CustomTestProvider
  public Collection<TestFunction> everyRoundDealsItsDamageFromEveryGunItFits() {
    return ROWS.stream()
        .map(
            row ->
                new TestFunction(
                    BATCH,
                    "ammogametest.%s_on_%s"
                        .formatted(row.round().id(), row.target().name().toLowerCase(Locale.ROOT)),
                    TEMPLATE,
                    LIMIT,
                    0L,
                    true,
                    context -> shootEachGun(context, row)))
        .toList();
  }

  @BeforeBatch(batchId = PLAYER_BATCH)
  public void pvpOn(final ServerWorld world) {
    holdSteady(world);
    FirearmTestSupport.setPvp(world, true);
  }

  @AfterBatch(batchId = PLAYER_BATCH)
  public void pvpDone(final ServerWorld world) {
    FirearmTestSupport.restorePvp(world);
    letGo(world);
  }

  @GameTest(templateName = TEMPLATE, batchId = PLAYER_BATCH, tickLimit = LIMIT)
  public void aRubberRoundFromAnyGunLeavesAPlayerAtOneHealth(final TestContext context) {
    final ServerPlayerEntity shooter = shooter(context);
    final ServerPlayerEntity target =
        ConnectedTestPlayer.join(context, "rubber-target")
            .standingAt(context, TARGET)
            .inSurvival()
            .ticking()
            .player();
    target.getHungerManager().setFoodLevel(TOO_HUNGRY_TO_HEAL);
    final Iterator<ItemStack> guns =
        Stream.of(Round.RUBBER_PISTOL, Round.RUBBER_SHELL)
            .flatMap(round -> FirearmTestSupport.everyGunLoadedWith(round).stream())
            .iterator();
    context.waitAndRun(JOIN_PROTECTION_TICKS, () -> spareWithEach(context, shooter, target, guns));
  }

  private static void spareWithEach(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final ServerPlayerEntity target,
      final Iterator<ItemStack> guns) {
    if (!guns.hasNext()) {
      ConnectedTestPlayer.finish(context, target);
      return;
    }
    final ItemStack gun = guns.next();
    target.setHealth(BARELY_ALIVE);
    fireAt(context, shooter, gun, target, BODY);
    context.waitAndRun(
        FLIGHT_TICKS,
        () -> {
          context.assertTrue(target.isAlive(), "a rubber round kills nobody");
          context.assertEquals(target.getHealth(), 1.0F, "the health of a player shot by " + gun);
          spareWithEach(context, shooter, target, guns);
        });
  }

  private static void onlyThePiercingGunGoesThroughHisShield(
      final TestContext context, final ItemStack piercing) {
    final ServerPlayerEntity shooter = shooter(context);
    final BailiffEntity bailiff = (BailiffEntity) roomy(context, VaultEnemies.BAILIFF);
    bailiff.setBodyYaw(180.0F);
    bailiff.setHeadYaw(180.0F);
    context.assertTrue(bailiff.isShieldUp(), "The Bailiff starts with his shield up");
    fireAt(context, shooter, loaded(Firearm.MARKSMAN_RIFLE, Round.RIFLE), bailiff, BODY);
    context.waitAndRun(
        FLIGHT_TICKS,
        () -> {
          context.assertEquals(
              bailiff.getHealth(), ROOMY_HEALTH, "the health of a Bailiff who blocked");
          fireAt(context, shooter, piercing, bailiff, BODY);
          when(
              context,
              FLIGHT_TICKS,
              () -> bailiff.getHealth() < ROOMY_HEALTH,
              "The piercing shot should go through the shield",
              context::complete);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "ammo-shield", tickLimit = LIMIT)
  public void anArmourPiercingRoundGoesThroughTheBailiffsShield(final TestContext context) {
    onlyThePiercingGunGoesThroughHisShield(
        context, loaded(Firearm.MARKSMAN_RIFLE, Round.ARMOUR_PIERCING_RIFLE));
  }

  @GameTest(templateName = TEMPLATE, batchId = "ammo-shield-enchanted", tickLimit = LIMIT)
  public void aPiercingEnchantmentGoesThroughTheBailiffsShield(final TestContext context) {
    final ItemStack gun = loaded(Firearm.MARKSMAN_RIFLE, Round.RIFLE);
    gun.addEnchantment(
        context
            .getWorld()
            .getRegistryManager()
            .get(RegistryKeys.ENCHANTMENT)
            .entryOf(Enchantments.PIERCING),
        1);
    onlyThePiercingGunGoesThroughHisShield(context, gun);
  }

  @GameTest(templateName = TEMPLATE, batchId = "ammo-suppressed-subsonic", tickLimit = LIMIT)
  public void aSuppressedSubsonicShotIsHeardAtFourBlocksFromEveryGun(final TestContext context) {
    final ServerPlayerEntity shooter = shooter(context);
    SUPPRESSED_GUNS.forEach(
        (suppressor, guns) ->
            guns.forEach(
                gun -> {
                  final Round round =
                      gun.rounds() == RoundKind.RIFLE
                          ? Round.SUBSONIC_RIFLE
                          : Round.SUBSONIC_PISTOL;
                  final ItemStack stack = loaded(gun, round);
                  FittedMods.fit(shooter, stack, new ItemStack(Gunsmithing.mod(suppressor)))
                      .orElseThrow();
                  shooter.setStackInHand(Hand.MAIN_HAND, stack);
                  context.assertEquals(
                      GunInfo.held(shooter, Hand.MAIN_HAND)
                          .orElseThrow()
                          .stats()
                          .get(GunStat.HEARD_AT),
                      SUPPRESSED_SUBSONIC_HEARD_AT,
                      "blocks a %s with a %s is heard at".formatted(gun.id(), suppressor.id()));
                }));
    context.complete();
  }

  private static ItemStack worn(final int shots) {
    final ItemStack gun = new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL));
    new GunContents(
            new ItemStack(Gunsmithing.round(Round.HOLLOW_POINT_PISTOL)),
            List.of(new ItemStack(Gunsmithing.round(Round.SUBSONIC_PISTOL), 5)),
            0,
            shots,
            0,
            false,
            false)
        .putIn(gun);
    return gun;
  }

  @GameTest(templateName = TEMPLATE, batchId = CLEANING_BATCH, tickLimit = LIMIT)
  public void gunOilClearsAllWearForOneUse(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, "gun-cleaner")
            .standingAt(context, TARGET)
            .inSurvival()
            .ticking()
            .player();
    final ItemStack oil = new ItemStack(Gunsmithing.gunOil());
    player.setStackInHand(Hand.MAIN_HAND, oil);
    player.setStackInHand(Hand.OFF_HAND, worn(75));
    context.assertEquals(oil.getMaxDamage(), 16, "the uses in a bottle of gun oil");
    player.interactionManager.interactItem(player, context.getWorld(), oil, Hand.MAIN_HAND);
    when(
        context,
        CLEANING_TICKS + 2,
        () -> GunContents.of(player.getOffHandStack()).wear() == 0,
        "Holding use for 60 ticks should clear all wear",
        () -> {
          final GunContents kept = GunContents.of(player.getOffHandStack());
          context.assertEquals(player.getMainHandStack().getDamage(), 1, "the uses spent");
          context.assertTrue(
              kept.chamber().isOf(Gunsmithing.round(Round.HOLLOW_POINT_PISTOL))
                  && kept.count() == 6,
              "cleaning should leave the rounds alone: " + kept);
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @BeforeBatch(batchId = JAMS_BATCH)
  public void setJams(final ServerWorld world) {
    settings =
        TestSettings.of(GunConfig.GUN_CLEAN_SHOTS, 20).and(GunConfig.GUN_JAM_START, 5).apply(world);
  }

  @AfterBatch(batchId = JAMS_BATCH)
  public void restoreJams(final ServerWorld world) {
    settings.close();
  }

  @GameTest(templateName = TEMPLATE, batchId = JAMS_BATCH, tickLimit = LIMIT)
  public void aGunJamsByTheWorldsSettings(final TestContext context) {
    final ServerPlayerEntity player = shooter(context);
    player.setStackInHand(Hand.MAIN_HAND, loaded(Firearm.CARBINE));
    final GunStats stats = GunInfo.held(player, Hand.MAIN_HAND).orElseThrow().stats();
    context.assertEquals(stats.get(GunStat.CLEAN_SHOTS), 20.0, "the shots that never jam");
    context.assertEquals(stats.get(GunStat.FAILURE_START), 5.0, "the first jam chance");
    context.assertEquals(stats.get(GunStat.FAILURE_STEP), 1.0, "the chance added a shot");
    context.assertEquals(stats.get(GunStat.FAILURE_MAX), 15.0, "the highest jam chance");
    context.complete();
  }
}
