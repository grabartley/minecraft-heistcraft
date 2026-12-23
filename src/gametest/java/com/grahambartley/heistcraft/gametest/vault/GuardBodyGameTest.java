package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.body.BodyState;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.GuardLures;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunStat;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public final class GuardBodyGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "guard-bodies";
  private static final int LIMIT = 100;
  private static final float FACING_THE_MIDDLE = 90.0f;
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos NEAR_LEFT = new BlockPos(2, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final int LONG_SLEEP = 1000;
  private static final int SHORT_SLEEP = 10;
  private static final int SEARCH_TICKS = 10;
  private static final int PAST_THE_VANILLA_REMOVAL = 40;
  private static final double HEARD_AT = 48.0;
  private static final double HEARD_CLOSE = 4.0;
  private static final String SUPPRESSED = "suppressed";

  static {
    GunEvents.STATS.register(
        (holder, gun, stats) ->
            gun.getName().getString().equals(SUPPRESSED)
                ? stats.with(GunStat.SUPPRESSED, 1.0).with(GunStat.HEARD_AT, HEARD_CLOSE)
                : stats);
  }

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity player(final TestContext context, final BlockPos at) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, at).player();
  }

  private static CountingOrderEntity guard(
      final TestContext context, final VaultTestRig rig, final BlockPos at) {
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, at);
    guard.setAiDisabled(true);
    guard.setHeadYaw(FACING_THE_MIDDLE);
    return guard;
  }

  private static CountingOrderEntity killed(
      final TestContext context, final VaultTestRig rig, final BlockPos at) {
    final CountingOrderEntity guard = guard(context, rig, at);
    guard.damage(guard.getDamageSources().generic(), Float.MAX_VALUE);
    return guard;
  }

  private static ItemStack suppressedPistol() {
    final ItemStack gun = FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL);
    gun.set(DataComponentTypes.CUSTOM_NAME, Text.literal(SUPPRESSED));
    return gun;
  }

  private static int heat(final VaultTestRig rig) {
    return rig.site().run().heat();
  }

  private static void fire(final ServerPlayerEntity player, final Firearm gun) {
    fire(player, gun, ItemStack.EMPTY);
  }

  private static void fire(
      final ServerPlayerEntity player, final Firearm gun, final ItemStack round) {
    GunEvents.FIRED
        .invoker()
        .fired(
            new GunEvents.Shot(
                player,
                Hand.MAIN_HAND,
                new ItemStack(Gunsmithing.gun(gun)),
                round,
                null,
                HEARD_AT));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void loudShotsAddNoiseHeatWithNobodyWatching(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, MIDDLE);
    fire(player, Firearm.SERVICE_PISTOL);
    fire(player, Firearm.SERVICE_PISTOL);
    context.assertEquals(heat(rig), 10, "heat from two pistol shots in one second");
    fire(player, Firearm.CARBINE);
    context.assertEquals(heat(rig), 25, "heat after a carbine shot too");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSuppressedShotOnlyDrawsGuardsInEarshot(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity near = guard(context, rig, MIDDLE);
    final CountingOrderEntity far = guard(context, rig, RIGHT);
    near.setHeadYaw(-FACING_THE_MIDDLE);
    far.setHeadYaw(-FACING_THE_MIDDLE);
    player.setStackInHand(Hand.MAIN_HAND, suppressedPistol());
    player.setPitch(-90.0f);
    context.assertEquals(
        GunShooting.fire(context.getWorld(), player, Hand.MAIN_HAND, 0.0f, null),
        GunShooting.Outcome.FIRED,
        "the outcome of a loaded suppressed shot");
    context.assertEquals(heat(rig), 0, "heat from a suppressed shot");
    context.assertTrue(GuardLures.of(near).isPresent(), "A guard in earshot should come");
    context.assertTrue(GuardLures.of(far).isEmpty(), "A guard out of earshot should not");
    rig.finish(player);
  }

  private static void breaksWithItsLastShot(
      final TestContext context, final ItemStack gun, final int heat) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    gun.setDamage(gun.getMaxDamage() - 1);
    player.setStackInHand(Hand.MAIN_HAND, gun);
    player.setPitch(-90.0f);
    GunShooting.fire(context.getWorld(), player, Hand.MAIN_HAND, 0.0f, null);
    context.assertTrue(player.getMainHandStack().isEmpty(), "The last shot should break the gun");
    context.assertEquals(heat(rig), heat, "heat from a gun's last shot");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGunThatBreaksIsAsLoudAsItWas(final TestContext context) {
    breaksWithItsLastShot(context, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL), 10);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSuppressedGunThatBreaksIsStillQuiet(final TestContext context) {
    breaksWithItsLastShot(context, suppressedPistol(), 0);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBreachingShellRaisesTheAlarm(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, MIDDLE);
    fire(player, Firearm.PUMP_SHOTGUN, new ItemStack(Gunsmithing.round(Round.BREACHING_SHELL)));
    context.assertTrue(
        rig.site().run().band().atLeast(HeatBand.ALARM),
        "A breaching shell should raise the alarm");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aRubberRoundKnocksAGuardOut(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity guard = guard(context, rig, NEAR_LEFT);
    guard.setHealth(1.0f);
    FirearmTestSupport.fireAt(
        context,
        player,
        FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL, Round.RUBBER_PISTOL),
        guard,
        FirearmTestSupport.BODY);
    when(
        context,
        SEARCH_TICKS,
        () -> guard.bodyState() == BodyState.KNOCKED_OUT,
        "A guard dropped by a rubber round should be knocked out",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anyExplosionRaisesTheAlarmAndDrawsGuards(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = guard(context, rig, RIGHT);
    final Vec3d at = context.getAbsolute(Vec3d.ofCenter(LEFT));
    context.getWorld().createExplosion(null, at.x, at.y, at.z, 0.1f, World.ExplosionSourceType.MOB);
    context.assertTrue(
        rig.site().run().band().atLeast(HeatBand.ALARM), "An explosion should raise the alarm");
    context.assertTrue(
        GuardLures.of(guard)
            .filter(heard -> heard.pos().equals(BlockPos.ofFloored(at)))
            .isPresent(),
        "A guard in earshot should go to the explosion");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aKilledGuardIsFoundOnceAsABody(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity body = killed(context, rig, MIDDLE);
    guard(context, rig, RIGHT);
    when(
        context,
        SEARCH_TICKS,
        () -> body.body().found(),
        "A guard facing a body should find it",
        () -> {
          context.assertEquals(heat(rig), 20, "heat for a dead body");
          context.waitAndRun(
              PAST_THE_VANILLA_REMOVAL,
              () -> {
                context.assertFalse(body.isRemoved(), "The body should stay");
                context.assertTrue(heat(rig) <= 20, "One body should add heat once");
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aHiddenBodyIsNotFound(final TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(MIDDLE.offset(Direction.WEST), Blocks.STONE);
    context.setBlockState(MIDDLE.offset(Direction.NORTH), Blocks.STONE);
    context.setBlockState(MIDDLE.offset(Direction.SOUTH), Blocks.STONE);
    context.setBlockState(MIDDLE.down(), Blocks.STONE);
    final CountingOrderEntity body = killed(context, rig, MIDDLE);
    guard(context, rig, RIGHT);
    context.waitAndRun(
        SEARCH_TICKS,
        () -> {
          context.assertFalse(body.body().found(), "A body closed in on four sides is hidden");
          context.assertEquals(heat(rig), 0, "heat for a hidden body");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoWakesStirsTheVault(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = guard(context, rig, MIDDLE);
    Stuns.knockOut(guard, SHORT_SLEEP);
    when(
        context,
        SHORT_SLEEP,
        guard::isLying,
        "A knocked out guard should lie down",
        () ->
            when(
                context,
                SHORT_SLEEP * 2,
                () -> !guard.isLying(),
                "He should get up again",
                () -> {
                  context.assertTrue(
                      rig.site().run().band().atLeast(HeatBand.STIRRING),
                      "A guard who wakes should raise heat to stirring");
                  rig.finish();
                }));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBodyIsCarriedAndPutDown(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
    final double walking = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    final CountingOrderEntity guard = guard(context, rig, MIDDLE);
    Stuns.knockOut(guard, LONG_SLEEP);
    when(
        context,
        SEARCH_TICKS,
        guard::isLying,
        "A knocked out guard should lie down",
        () -> {
          player.setSneaking(true);
          UseEntityCallback.EVENT
              .invoker()
              .interact(player, context.getWorld(), Hand.MAIN_HAND, guard, null);
          player.setSprinting(true);
          context.assertTrue(guard.carrierId() == player.getId(), "The player should carry him");
          context.assertFalse(player.isSprinting(), "A carrier cannot sprint");
          context.assertTrue(player.getMainHandStack().isEmpty(), "A carrier holds nothing");
          context.assertTrue(
              Math.abs(
                      player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)
                          - walking * 0.6)
                  < 1.0e-6,
              "A carrier walks at 60% speed");
          context.assertTrue(
              PlayerClips.playing(player, ClipChannel.POSE).isPresent(),
              "The carry clip should play");
          BodyCarrying.putDown(player);
          context.assertFalse(guard.isCarried(), "He should be on the ground");
          context.assertTrue(guard.bodyState() == BodyState.KNOCKED_OUT, "He should still be out");
          context.assertTrue(
              player.getMainHandStack().isOf(Items.DIAMOND_SWORD), "The sword should be back");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void freshBloodStirsAGuardWhoSeesIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CowEntity victim = context.spawnEntity(EntityType.COW, MIDDLE);
    victim.setAiDisabled(true);
    FirearmTestSupport.fireAt(context, player, suppressedPistol(), victim, FirearmTestSupport.BODY);
    when(
        context,
        SEARCH_TICKS,
        () -> victim.getHealth() < victim.getMaxHealth(),
        "The bullet should hit",
        () -> {
          player.changeGameMode(GameMode.SPECTATOR);
          context.assertEquals(heat(rig), 0, "heat before anyone sees the blood");
          guard(context, rig, RIGHT);
          when(
              context,
              SEARCH_TICKS,
              () -> rig.site().run().band().atLeast(HeatBand.STIRRING),
              "A guard who sees fresh blood should raise heat to stirring",
              () -> rig.finish(player));
        });
  }
}
