package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.ACROSS_THE_PAD;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.A_FEW_BLOCKS;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.LISTENER;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.SHOOTER;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.fire;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardAbove;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardFacingAway;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.heardShot;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.robber;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.RoundKind;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.GunStats;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

public final class GunfireGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final int STIRRING = 25;
  private static final int ALARM = 60;
  private static final int SHOTS_IN_A_SECOND = 10;
  private static final int TICKS_BETWEEN = 2;
  private static final float AT_THE_FLOOR = 90.0f;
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
  private static final BlockPos BESIDE = SHOOTER.east();
  private static final BlockPos WARD_LEFT = new BlockPos(1, 1, 7);
  private static final BlockPos SENSOR = new BlockPos(6, 1, 2);

  private static VaultTestRig rig(
      final TestContext context, final RegistryKey<VaultType> type, final LockMetal metal) {
    return VaultTestRig.build(context, type, metal);
  }

  private static VaultTestRig guarded(final TestContext context) {
    return rig(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static void assertHeat(
      final TestContext context, final VaultTestRig rig, final int heat, final String after) {
    context.assertEquals(rig.site().run().heat(), heat, "heat after " + after);
  }

  private static void fireAtTheFloor(
      final TestContext context, final ServerPlayerEntity player, final ItemStack gun) {
    player.setStackInHand(Hand.MAIN_HAND, gun);
    player.setPitch(AT_THE_FLOOR);
    context.assertEquals(
        GunShooting.fire(context.getWorld(), player, Hand.MAIN_HAND, 0.0f, null),
        GunShooting.Outcome.FIRED,
        "the outcome of a loaded shot from " + gun);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-range", tickLimit = 400)
  public void everyGunIsHeardToItsRangeAndNoFurther(final TestContext context) {
    checkRange(context, Stream.of(Firearm.values()).map(FirearmTestSupport::loaded).iterator());
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-subsonic-range", tickLimit = 400)
  public void aSubsonicRoundIsHeardAtHalfItsGunsRange(final TestContext context) {
    final ServerPlayerEntity shooter = robber(context);
    final List<ItemStack> guns = new ArrayList<>();
    for (final Round round : List.of(Round.SUBSONIC_PISTOL, Round.SUBSONIC_RIFLE)) {
      for (final ItemStack gun : FirearmTestSupport.everyGunLoadedWith(round)) {
        final double heard = statsHolding(shooter, gun).get(GunStat.HEARD_AT);
        final ItemStack plain = new ItemStack(gun.getItem());
        context.assertEquals(
            heard,
            statsHolding(shooter, plain).get(GunStat.HEARD_AT) * 0.5,
            "how far a subsonic round is heard from " + gun);
        guns.add(gun);
      }
    }
    ConnectedTestPlayer.leaveWithoutFinishing(context, shooter);
    checkRange(context, guns.iterator());
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-suppressed-subsonic", tickLimit = 400)
  public void aSuppressedSubsonicShotCarriesFourBlocksAndNobodyReacts(final TestContext context) {
    final ServerPlayerEntity shooter = robber(context);
    final List<ItemStack> guns = new ArrayList<>();
    SUPPRESSED_GUNS.forEach(
        (suppressor, fits) ->
            fits.forEach(
                firearm -> {
                  final ItemStack gun =
                      FirearmTestSupport.loaded(
                          firearm,
                          firearm.rounds() == RoundKind.RIFLE
                              ? Round.SUBSONIC_RIFLE
                              : Round.SUBSONIC_PISTOL);
                  FittedMods.fit(shooter, gun, new ItemStack(Gunsmithing.mod(suppressor)))
                      .orElseThrow();
                  context.assertEquals(
                      statsHolding(shooter, gun).get(GunStat.HEARD_AT),
                      4.0,
                      "blocks a %s with a %s is heard at".formatted(firearm.id(), suppressor.id()));
                  guns.add(gun);
                }));
    ConnectedTestPlayer.leaveWithoutFinishing(context, shooter);
    checkRange(context, guns.iterator());
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-breaching-range", tickLimit = LIMIT)
  public void aBreachingShellCarriesFurtherThanItsGun(final TestContext context) {
    final ServerPlayerEntity shooter = robber(context);
    final ItemStack breaching =
        FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN, Round.BREACHING_SHELL);
    context.assertEquals(
        statsHolding(shooter, FirearmTestSupport.loaded(Firearm.PUMP_SHOTGUN))
            .get(GunStat.HEARD_AT),
        64.0,
        "how far a plain shell is heard");
    context.assertEquals(
        statsHolding(shooter, breaching).get(GunStat.HEARD_AT),
        80.0,
        "how far a breaching shell is heard");
    ConnectedTestPlayer.leaveWithoutFinishing(context, shooter);
    checkRange(context, List.of(breaching).iterator());
  }

  private static GunStats statsHolding(final ServerPlayerEntity shooter, final ItemStack gun) {
    shooter.setStackInHand(Hand.MAIN_HAND, gun);
    return GunInfo.held(shooter, Hand.MAIN_HAND).orElseThrow().stats();
  }

  private static void checkRange(final TestContext context, final Iterator<ItemStack> guns) {
    if (!guns.hasNext()) {
      context.complete();
      return;
    }
    final ItemStack stack = guns.next();
    final String gun = stack.getItem().toString();
    final ServerPlayerEntity shooter = robber(context);
    final GunStats stats = statsHolding(shooter, stack);
    final double range = stats.get(GunStat.HEARD_AT);
    final MobEntity inside = guardAbove(context, shooter, Math.max(1.0, range - 1.0));
    final MobEntity outside = guardAbove(context, shooter, range + 1.0);
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        stack,
        shooter::getPos,
        () -> {
          context.assertEquals(
              heardShot(inside),
              !stats.flag(GunStat.SUPPRESSED),
              "whether a guard a block inside the range hears the " + gun);
          context.assertFalse(
              heardShot(outside), "A guard a block outside the range hears the " + gun);
          inside.discard();
          outside.discard();
          ConnectedTestPlayer.leaveWithoutFinishing(context, shooter);
          checkRange(context, guns);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-suppressed", tickLimit = LIMIT)
  public void aSuppressedShotBesideAGuardWhoCannotSeeItDoesNothing(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    final MobEntity guard = guardFacingAway(context, rig, BESIDE);
    fireAtTheFloor(context, player, FirearmTestSupport.suppressed(Firearm.SERVICE_PISTOL));
    context.assertFalse(heardShot(guard), "Nobody hears a suppressed shot");
    context.assertFalse(HeistWatchers.alertedTo(guard, player), "He should not be alerted");
    assertHeat(context, rig, 0, "a suppressed shot nobody saw");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-suppressed-seen", tickLimit = LIMIT)
  public void aSuppressedShotAGuardSeesAlertsHim(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.INSIDE)
            .player();
    final MobEntity guard = guardFacingAway(context, rig, WARD_LEFT);
    context.assertTrue(
        HeistWatchers.sighting(guard, player).isPresent(), "The guard sees the shooter");
    fireAtTheFloor(context, player, FirearmTestSupport.suppressed(Firearm.SERVICE_PISTOL));
    context.assertFalse(heardShot(guard), "Nobody hears a suppressed shot");
    context.assertTrue(HeistWatchers.alertedTo(guard, player), "A guard who sees it is alerted");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-heat", tickLimit = LIMIT)
  public void aHeardShotStirsTheWardThenAddsItsOwnHeat(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    guardFacingAway(context, rig, LISTENER);
    fire(player, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    assertHeat(context, rig, STIRRING + 10, "a pistol shot in a quiet ward");
    fire(player, Firearm.CARBINE, ACROSS_THE_PAD);
    assertHeat(context, rig, STIRRING + 25, "a carbine shot too");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-automatic", tickLimit = LIMIT)
  public void tenShotsInASecondAddTenHeat(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    guardFacingAway(context, rig, LISTENER);
    rig.heatTo(STIRRING);
    for (int shot = 0; shot < SHOTS_IN_A_SECOND; shot++) {
      context.runAtTick(
          1L + shot * TICKS_BETWEEN, () -> fire(player, Firearm.SUBMACHINE_GUN, ACROSS_THE_PAD));
    }
    context.runAtTick(
        1L + SHOTS_IN_A_SECOND * TICKS_BETWEEN - 1L,
        () -> {
          assertHeat(context, rig, STIRRING + 10, "ten submachine gun shots in a second");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-unheard", tickLimit = LIMIT)
  public void aShotNobodyHearsAddsNothing(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    guardFacingAway(context, rig, LISTENER);
    fire(player, Firearm.CARBINE, A_FEW_BLOCKS);
    fire(
        player,
        Firearm.PUMP_SHOTGUN,
        new ItemStack(Gunsmithing.round(Round.BREACHING_SHELL)),
        A_FEW_BLOCKS);
    assertHeat(context, rig, 0, "shots out of every guard's earshot");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-creative", tickLimit = LIMIT)
  public void aCreativePlayersShotDrawsNobody(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    player.changeGameMode(GameMode.CREATIVE);
    final MobEntity guard = guardFacingAway(context, rig, LISTENER);
    fire(player, Firearm.CARBINE, ACROSS_THE_PAD);
    context.assertFalse(heardShot(guard), "A creative player's shot draws nobody");
    assertHeat(context, rig, 0, "a creative player's shot");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-at-alarm", tickLimit = LIMIT)
  public void atAlarmAShotAddsNoHeat(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    guardFacingAway(context, rig, LISTENER);
    rig.heatTo(ALARM);
    fire(player, Firearm.CARBINE, ACROSS_THE_PAD);
    assertHeat(context, rig, ALARM, "a carbine shot at alarm");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-from-outside", tickLimit = LIMIT)
  public void aShotFromOutsideOnlyStirsTheWard(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    VaultEnemySupport.shrinkBounds(
        context, rig, new BlockPos(LISTENER.getX(), 0, 0), VaultTestRig.WARD_MAX);
    context.assertFalse(rig.site().contains(player.getBlockPos()), "The shooter stands outside");
    guardFacingAway(context, rig, LISTENER);
    fire(player, Firearm.CARBINE, ACROSS_THE_PAD);
    assertHeat(context, rig, STIRRING, "a shot from outside");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-breaching", tickLimit = LIMIT)
  public void aHeardBreachingShellRaisesTheAlarm(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    guardFacingAway(context, rig, LISTENER);
    fire(
        player,
        Firearm.PUMP_SHOTGUN,
        new ItemStack(Gunsmithing.round(Round.BREACHING_SHELL)),
        ACROSS_THE_PAD);
    assertHeat(context, rig, ALARM, "a breaching shell");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-breaching-outside", tickLimit = LIMIT)
  public void aBreachingShellHeardFromOutsideRaisesTheAlarm(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    final ServerPlayerEntity player = robber(context);
    VaultEnemySupport.shrinkBounds(
        context, rig, new BlockPos(LISTENER.getX(), 0, 0), VaultTestRig.WARD_MAX);
    context.assertFalse(rig.site().contains(player.getBlockPos()), "The shooter stands outside");
    guardFacingAway(context, rig, LISTENER);
    fire(
        player,
        Firearm.PUMP_SHOTGUN,
        new ItemStack(Gunsmithing.round(Round.BREACHING_SHELL)),
        ACROSS_THE_PAD);
    assertHeat(context, rig, ALARM, "a breaching shell from outside");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-reserve", tickLimit = LIMIT)
  public void sculkInTheDeepReserveHearsAShot(final TestContext context) {
    final VaultTestRig rig = rig(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    final ServerPlayerEntity near = robber(context);
    final ServerPlayerEntity far = robber(context);
    fire(far, Firearm.SERVICE_PISTOL, A_FEW_BLOCKS);
    assertHeat(context, rig, 0, "a shot out of the sculk's earshot");
    fire(near, Firearm.SERVICE_PISTOL, ACROSS_THE_PAD);
    assertHeat(context, rig, STIRRING + 10, "a shot the sculk hears");
    rig.finish(near, far);
  }

  @GameTest(templateName = TEMPLATE, batchId = "gunfire-last-shot", tickLimit = LIMIT)
  public void aGunThatBreaksIsAsLoudAsItWas(final TestContext context) {
    final VaultTestRig rig = guarded(context);
    guardFacingAway(context, rig, LISTENER);
    final ItemStack quiet = FirearmTestSupport.suppressed(Firearm.SERVICE_PISTOL);
    final ItemStack loud = FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL);
    final ServerPlayerEntity first = robber(context);
    final ServerPlayerEntity second = robber(context);
    List.of(quiet, loud).forEach(gun -> gun.setDamage(gun.getMaxDamage() - 1));
    fireAtTheFloor(context, first, quiet);
    context.assertTrue(first.getMainHandStack().isEmpty(), "The last shot breaks the gun");
    assertHeat(context, rig, 0, "a suppressed gun's last shot");
    fireAtTheFloor(context, second, loud);
    context.assertTrue(second.getMainHandStack().isEmpty(), "The last shot breaks the gun");
    assertHeat(context, rig, STIRRING + 10, "a loud gun's last shot");
    rig.finish(first, second);
  }
}
