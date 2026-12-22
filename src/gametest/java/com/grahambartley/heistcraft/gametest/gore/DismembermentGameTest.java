package com.grahambartley.heistcraft.gametest.gore;

import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.BODY;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.FLIGHT_TICKS;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.HEAD;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.LEG;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.TARGET;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.TEMPLATE;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.facingAway;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.fireAt;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.loaded;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.lookAt;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.roomy;
import static com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport.shooter;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.GoreConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.explosive.GrenadeBursts;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.shared.gore.api.Bodies;
import com.grahambartley.shared.gore.api.BodyPart;
import com.grahambartley.shared.gore.api.GoreEvents;
import com.grahambartley.shared.gore.api.Spray;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

public final class DismembermentGameTest implements FabricGameTest {

  private static final String BATCH = "gore";
  private static final String OFF_BATCH = "gore-off";
  private static final String PLAYERS_BATCH = "gore-players";
  private static final String PLAYERS_OFF_BATCH = "gore-players-off";
  private static final String NO_PVP_BATCH = "gore-no-pvp";
  private static final BlockPos PAST_SHOTGUN_REACH = new BlockPos(4, 1, 8);
  private static final int TICK_LIMIT = 40;
  private static final int PLAYER_READY = 62;
  private static final Identifier LUCK_PHASE = Identifier.of(HeistCraft.MOD_ID, "test_luck");
  private static final Identifier SEEN_PHASE = Identifier.of(HeistCraft.MOD_ID, "test_seen");
  private static final float HURT = 12.0F;
  private static final float AXE_BLOW = 9.0F;

  private enum Luck {
    UNDER_10_PERCENT(0.0F, 0.1F, 4),
    UNDER_20_PERCENT(0.0F, 0.2F, 8),
    FROM_20_TO_40_PERCENT(0.2F, 0.4F, 8),
    FROM_40_TO_50_PERCENT(0.4F, 0.5F, 4),
    FROM_50_TO_60_PERCENT(0.5F, 0.6F, 4);

    private final long seed;

    Luck(final float from, final float to, final int draws) {
      seed =
          LongStream.iterate(0L, next -> next + 1L)
              .filter(
                  candidate -> {
                    final Random random = Random.create(candidate);
                    return IntStream.range(0, draws)
                        .mapToDouble(draw -> random.nextFloat())
                        .allMatch(roll -> roll >= from && roll < to);
                  })
              .findFirst()
              .orElseThrow();
    }
  }

  private static final Map<UUID, Luck> LUCK = new ConcurrentHashMap<>();
  private static final Map<UUID, Optional<Spray>> SPRAYED = new ConcurrentHashMap<>();

  private static GoreConfig previousGore = GoreConfig.DEFAULT;

  static {
    ServerLivingEntityEvents.AFTER_DAMAGE.addPhaseOrdering(LUCK_PHASE, Event.DEFAULT_PHASE);
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        LUCK_PHASE, (victim, source, dealt, taken, blocked) -> deal(victim));
    ServerLivingEntityEvents.AFTER_DEATH.addPhaseOrdering(LUCK_PHASE, Event.DEFAULT_PHASE);
    ServerLivingEntityEvents.AFTER_DEATH.register(LUCK_PHASE, (victim, source) -> deal(victim));
    GoreEvents.SPRAY.addPhaseOrdering(Event.DEFAULT_PHASE, SEEN_PHASE);
    GoreEvents.SPRAY.register(
        SEEN_PHASE,
        (victim, source, spray) -> {
          SPRAYED.put(victim.getUuid(), spray);
          return spray;
        });
  }

  private static void deal(final LivingEntity victim) {
    final Luck luck = LUCK.get(victim.getUuid());
    if (luck != null) {
      victim.getRandom().setSeed(luck.seed);
    }
  }

  private static <T extends LivingEntity> T lucky(final T victim, final Luck luck) {
    LUCK.put(victim.getUuid(), luck);
    return victim;
  }

  private static void setUp(final ServerWorld world, final GoreConfig gore) {
    setUp(world, gore, true);
  }

  private static void setUp(final ServerWorld world, final GoreConfig gore, final boolean pvp) {
    FirearmTestSupport.holdSteady();
    FirearmTestSupport.setPvp(world, pvp);
    previousGore = ServerConfigHolder.current().gore();
    setGore(gore);
  }

  private static void tearDown(final ServerWorld world) {
    setGore(previousGore);
    FirearmTestSupport.restorePvp(world);
    FirearmTestSupport.letGo();
    LUCK.clear();
    SPRAYED.clear();
  }

  private static void setGore(final GoreConfig gore) {
    ServerConfigHolder.service().orElseThrow().update(ServerConfigHolder.current().withGore(gore));
  }

  @BeforeBatch(batchId = BATCH)
  public void on(final ServerWorld world) {
    setUp(world, GoreConfig.DEFAULT);
  }

  @AfterBatch(batchId = BATCH)
  public void onDone(final ServerWorld world) {
    tearDown(world);
  }

  @BeforeBatch(batchId = OFF_BATCH)
  public void off(final ServerWorld world) {
    setUp(world, GoreConfig.DEFAULT.withDismembermentEnabled(false));
  }

  @AfterBatch(batchId = OFF_BATCH)
  public void offDone(final ServerWorld world) {
    tearDown(world);
  }

  @BeforeBatch(batchId = PLAYERS_BATCH)
  public void players(final ServerWorld world) {
    setUp(world, GoreConfig.DEFAULT);
  }

  @AfterBatch(batchId = PLAYERS_BATCH)
  public void playersDone(final ServerWorld world) {
    tearDown(world);
  }

  @BeforeBatch(batchId = PLAYERS_OFF_BATCH)
  public void playersOff(final ServerWorld world) {
    setUp(world, GoreConfig.DEFAULT.withPlayersCanBeMaimed(false));
  }

  @AfterBatch(batchId = PLAYERS_OFF_BATCH)
  public void playersOffDone(final ServerWorld world) {
    tearDown(world);
  }

  @BeforeBatch(batchId = NO_PVP_BATCH)
  public void noPvp(final ServerWorld world) {
    setUp(world, GoreConfig.DEFAULT, false);
  }

  @AfterBatch(batchId = NO_PVP_BATCH)
  public void noPvpDone(final ServerWorld world) {
    tearDown(world);
  }

  private static List<BodyPart> lost(final LivingEntity victim) {
    return Arrays.stream(BodyPart.values()).filter(part -> Bodies.missing(victim, part)).toList();
  }

  private static void checkLegShot(
      final TestContext context,
      final EntityType<? extends MobEntity> type,
      final ItemStack gun,
      final Luck luck,
      final boolean severs) {
    checkLegShot(context, lucky(roomy(context, type), luck), gun, severs);
  }

  private static void checkLegShot(
      final TestContext context,
      final MobEntity target,
      final ItemStack gun,
      final boolean severs) {
    final ServerPlayerEntity shooter = shooter(context);
    context.runAtTick(1, () -> fireAt(context, shooter, gun, target, LEG));
    context.runAtTick(
        1 + FLIGHT_TICKS,
        () -> {
          context.assertTrue(target.getHealth() < target.getMaxHealth(), "the shot lands");
          final List<BodyPart> lost = lost(target);
          context.assertEquals(lost.size(), severs ? 1 : 0, "the parts lost, " + lost);
          context.assertTrue(
              List.of(BodyPart.RIGHT_LEG, BodyPart.LEFT_LEG).containsAll(lost),
              "a shot in the leg takes a leg, not " + lost);
          context.complete();
        });
  }

  private static TestFunction test(
      final String batch, final String name, final Consumer<TestContext> body) {
    return new TestFunction(
        batch, "dismembermentgametest." + name, TEMPLATE, TICK_LIMIT, 0L, true, body);
  }

  private static TestFunction legShot(
      final String name,
      final EntityType<? extends MobEntity> type,
      final Firearm gun,
      final Round round,
      final Luck luck,
      final boolean severs) {
    return test(
        BATCH, name, context -> checkLegShot(context, type, loaded(gun, round), luck, severs));
  }

  @CustomTestProvider
  public Collection<TestFunction> aGunTakesALegByItsOwnChance() {
    return List.of(
        legShot(
            "marksmanrifleinitschance",
            EntityType.HUSK,
            Firearm.MARKSMAN_RIFLE,
            Round.RIFLE,
            Luck.UNDER_20_PERCENT,
            true),
        legShot(
            "marksmanriflepastitschance",
            EntityType.HUSK,
            Firearm.MARKSMAN_RIFLE,
            Round.RIFLE,
            Luck.FROM_20_TO_40_PERCENT,
            false),
        legShot(
            "pumpshotgunuptoclose",
            EntityType.VILLAGER,
            Firearm.PUMP_SHOTGUN,
            Round.SHELL,
            Luck.UNDER_20_PERCENT,
            true),
        legShot(
            "hollowpointfromapistol",
            EntityType.PILLAGER,
            Firearm.SERVICE_PISTOL,
            Round.HOLLOW_POINT_PISTOL,
            Luck.FROM_20_TO_40_PERCENT,
            true),
        legShot(
            "plainpistolround",
            EntityType.HUSK,
            Firearm.SERVICE_PISTOL,
            Round.PISTOL,
            Luck.UNDER_20_PERCENT,
            false));
  }

  @CustomTestProvider
  public Collection<TestFunction> bodiesThatNeverLoseParts() {
    return List.of(
        legShot(
            "auditor",
            VaultEnemies.AUDITOR,
            Firearm.SERVICE_PISTOL,
            Round.HOLLOW_POINT_PISTOL,
            Luck.UNDER_20_PERCENT,
            false),
        legShot(
            "warden",
            EntityType.WARDEN,
            Firearm.SERVICE_PISTOL,
            Round.HOLLOW_POINT_PISTOL,
            Luck.UNDER_20_PERCENT,
            false),
        legShot(
            "abodyshapenotinthedata",
            EntityType.CREEPER,
            Firearm.SERVICE_PISTOL,
            Round.HOLLOW_POINT_PISTOL,
            Luck.UNDER_20_PERCENT,
            false));
  }

  private static TestFunction killingHeadshot(
      final String name, final Firearm gun, final Luck luck, final List<BodyPart> expected) {
    return test(
        BATCH,
        name,
        context -> {
          final MobEntity target = lucky(facingAway(context, EntityType.HUSK), luck);
          target.setHealth(1.0F);
          final ServerPlayerEntity shooter = shooter(context);
          context.runAtTick(1, () -> fireAt(context, shooter, loaded(gun), target, HEAD));
          context.runAtTick(
              1 + FLIGHT_TICKS,
              () -> {
                context.assertTrue(target.isDead(), "the headshot kills");
                context.assertEquals(lost(target), expected, "the parts the corpse lost");
                context.complete();
              });
        });
  }

  @CustomTestProvider
  public Collection<TestFunction> aKillingHeadshotTakesTheHeadHalfTheTime() {
    return List.of(
        killingHeadshot(
            "marksmanheadshotinitschance",
            Firearm.MARKSMAN_RIFLE,
            Luck.FROM_40_TO_50_PERCENT,
            List.of(BodyPart.HEAD)),
        killingHeadshot(
            "marksmanheadshotpastitschance",
            Firearm.MARKSMAN_RIFLE,
            Luck.FROM_50_TO_60_PERCENT,
            List.of()),
        killingHeadshot("carbineheadshot", Firearm.CARBINE, Luck.FROM_40_TO_50_PERCENT, List.of()));
  }

  private static TestFunction shrapnel(final String name, final Luck luck, final int parts) {
    return test(
        BATCH,
        name,
        context -> {
          final MobEntity target = lucky(roomy(context, EntityType.HUSK), luck);
          final ServerPlayerEntity thrower = shooter(context);
          GrenadeBursts.shrapnel(
              context.getWorld(),
              target.getBoundingBox().getCenter().add(0.0, 0.0, -1.0),
              thrower,
              null);
          context.assertTrue(target.getHealth() < target.getMaxHealth(), "the shrapnel lands");
          final List<BodyPart> lost = lost(target);
          context.assertEquals(lost.size(), parts, "the parts lost to shrapnel, " + lost);
          context.assertFalse(lost.contains(BodyPart.HEAD), "shrapnel never takes a head");
          context.complete();
        });
  }

  @CustomTestProvider
  public Collection<TestFunction> shrapnelTakesALimbByItsOwnChance() {
    return List.of(
        shrapnel("shrapnelinitschance", Luck.UNDER_20_PERCENT, 1),
        shrapnel("shrapnelpastitschance", Luck.FROM_20_TO_40_PERCENT, 0));
  }

  @GameTest(templateName = TEMPLATE, batchId = OFF_BATCH, tickLimit = TICK_LIMIT)
  public void nothingComesOffWithDismembermentOff(final TestContext context) {
    checkLegShot(
        context,
        EntityType.HUSK,
        loaded(Firearm.SERVICE_PISTOL, Round.HOLLOW_POINT_PISTOL),
        Luck.UNDER_20_PERCENT,
        false);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aShotgunPastFiveBlocksTakesNothing(final TestContext context) {
    checkLegShot(
        context,
        lucky(roomy(context, EntityType.HUSK, PAST_SHOTGUN_REACH), Luck.UNDER_20_PERCENT),
        loaded(Firearm.PUMP_SHOTGUN),
        false);
  }

  private static void chopALeg(
      final TestContext context, final LivingEntity target, final int parts) {
    final ServerPlayerEntity axeman = shooter(context);
    axeman.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
    lookAt(axeman, target, LEG);
    target.setHealth(HURT);
    target.damage(context.getWorld().getDamageSources().playerAttack(axeman), AXE_BLOW);
    context.assertTrue(
        target.isAlive() && target.getHealth() < HURT, "the axe hurts and does not kill");
    context.assertEquals(lost(target).size(), parts, "the parts lost to the axe, " + lost(target));
  }

  private static void chopAHusk(final TestContext context, final int parts) {
    chopALeg(context, lucky(facingAway(context, EntityType.HUSK), Luck.UNDER_10_PERCENT), parts);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAxeTakesALeg(final TestContext context) {
    chopAHusk(context, 1);
  }

  @GameTest(templateName = TEMPLATE, batchId = OFF_BATCH, tickLimit = TICK_LIMIT)
  public void anAxeTakesNothingWithDismembermentOff(final TestContext context) {
    chopAHusk(context, 0);
  }

  private static TestFunction sprayed(final String name, final Firearm gun, final Spray expected) {
    return test(
        BATCH,
        name,
        context -> {
          final MobEntity target = roomy(context, EntityType.HUSK);
          final ServerPlayerEntity shooter = shooter(context);
          context.runAtTick(1, () -> fireAt(context, shooter, loaded(gun), target, BODY));
          context.runAtTick(
              1 + FLIGHT_TICKS,
              () -> {
                context.assertEquals(
                    SPRAYED.get(target.getUuid()), Optional.of(expected), "the blood drawn");
                context.complete();
              });
        });
  }

  @CustomTestProvider
  public Collection<TestFunction> aShotgunScattersBlood() {
    return List.of(
        sprayed("shotgunblood", Firearm.PUMP_SHOTGUN, Spray.SCATTER),
        sprayed("pistolblood", Firearm.SERVICE_PISTOL, Spray.SHOT));
  }

  private static void onAPlayer(
      final TestContext context,
      final String name,
      final Luck luck,
      final Consumer<ServerPlayerEntity> body) {
    final ServerPlayerEntity target =
        lucky(
            ConnectedTestPlayer.join(context, name)
                .standingAt(context, TARGET)
                .inSurvival()
                .player(),
            luck);
    context.runAtEveryTick(
        () -> {
          if (!target.isRemoved()) {
            target.playerTick();
          }
        });
    context.runAtTick(PLAYER_READY, () -> body.accept(target));
  }

  private static void chopAPlayer(final TestContext context, final int parts) {
    onAPlayer(
        context,
        "gore-chopped",
        Luck.UNDER_10_PERCENT,
        target -> {
          chopALeg(context, target, parts);
          ConnectedTestPlayer.finish(context, target);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PLAYERS_BATCH, tickLimit = PLAYER_READY + TICK_LIMIT)
  public void aPlayerLosesALegToAnAxe(final TestContext context) {
    chopAPlayer(context, 1);
  }

  @GameTest(
      templateName = TEMPLATE,
      batchId = PLAYERS_OFF_BATCH,
      tickLimit = PLAYER_READY + TICK_LIMIT)
  public void anAxeTakesNothingFromASparedPlayer(final TestContext context) {
    chopAPlayer(context, 0);
  }

  private static void shootAPlayersLeg(
      final TestContext context, final boolean lands, final int parts) {
    final ServerPlayerEntity shooter = shooter(context);
    onAPlayer(
        context,
        "gore-shot",
        Luck.UNDER_20_PERCENT,
        target -> {
          fireAt(
              context,
              shooter,
              loaded(Firearm.SERVICE_PISTOL, Round.HOLLOW_POINT_PISTOL),
              target,
              LEG);
          context.waitAndRun(
              FLIGHT_TICKS,
              () -> {
                context.assertEquals(
                    target.getHealth() < target.getMaxHealth(), lands, "whether the shot hurts");
                context.assertEquals(lost(target).size(), parts, "the parts the player lost");
                ConnectedTestPlayer.finish(context, target);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = PLAYERS_BATCH, tickLimit = PLAYER_READY + TICK_LIMIT)
  public void aPlayerLosesALegToAnotherPlayer(final TestContext context) {
    shootAPlayersLeg(context, true, 1);
  }

  @GameTest(
      templateName = TEMPLATE,
      batchId = PLAYERS_OFF_BATCH,
      tickLimit = PLAYER_READY + TICK_LIMIT)
  public void aPlayerStaysWholeWithPlayersSpared(final TestContext context) {
    shootAPlayersLeg(context, true, 0);
  }

  @GameTest(templateName = TEMPLATE, batchId = NO_PVP_BATCH, tickLimit = PLAYER_READY + TICK_LIMIT)
  public void aPlayerStaysWholeWithPvpOff(final TestContext context) {
    shootAPlayersLeg(context, false, 0);
  }
}
