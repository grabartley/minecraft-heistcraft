package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.ACROSS_THE_PAD;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.fire;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardAbove;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.guardFacingAway;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.heardShot;
import static com.grahambartley.heistcraft.gametest.vault.GunfireScene.robber;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.awareness;

import com.grahambartley.heistcraft.awareness.GunBeams;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunMod;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.disguise.ConcealedGuns;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.shared.awareness.api.Watcher;
import com.grahambartley.shared.guns.api.FittedMods;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunLight;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class WeaponModGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 200;
  private static final int A_FEW_REPORTS = 20;
  private static final int NOON = 6000;
  private static final double CLEAR_OF_THE_PAD = 40.0;
  private static final float EAST = -90.0f;
  private static final float WEST = 90.0f;
  private static final float UP_AT_THE_PLAYER = -28.0f;
  private static final BlockPos BEHIND_THE_GUARD = new BlockPos(1, 1, 1);

  private static ItemStack with(
      final ServerPlayerEntity player, final Firearm gun, final ItemStack mod) {
    final ItemStack stack = FirearmTestSupport.loaded(gun);
    FittedMods.fit(player, stack, mod).orElseThrow();
    return stack;
  }

  private static ItemStack with(
      final ServerPlayerEntity player, final Firearm gun, final GunMod mod) {
    return with(player, gun, new ItemStack(Gunsmithing.mod(mod)));
  }

  private static ServerPlayerEntity facingEast(final TestContext context, final BlockPos at) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, at).player();
    player.setYaw(EAST);
    player.setHeadYaw(EAST);
    player.setPitch(0.0f);
    return player;
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-laser", tickLimit = LIMIT)
  public void aLaserGivesAwayAPlayerTheGuardCannotSee(final TestContext context) {
    final VaultTestRig rig = WatcherScene.rig(context);
    final ServerPlayerEntity player = facingEast(context, BEHIND_THE_GUARD);
    final MobEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, WatcherScene.MIDDLE);
    guard.setAiDisabled(true);
    guard.setHeadYaw(EAST);
    player.setStackInHand(Hand.MAIN_HAND, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL));
    context.waitAndRun(
        A_FEW_REPORTS,
        () -> {
          context.assertEquals(
              awareness(guard, player), 0.0, "awareness of a player behind with no laser");
          player.setStackInHand(
              Hand.MAIN_HAND, with(player, Firearm.SERVICE_PISTOL, GunMod.LASER_SIGHT));
          when(
              context,
              A_FEW_REPORTS,
              () -> HeistWatchers.alertedTo(guard, player),
              "A guard who sees the beam should be alerted to the player holding it",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "tracer-path", tickLimit = LIMIT)
  public void aTracerGivesAwayAPlayerTheGuardCannotSee(final TestContext context) {
    final VaultTestRig rig = WatcherScene.rig(context);
    final ServerPlayerEntity player = facingEast(context, BEHIND_THE_GUARD);
    final MobEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, WatcherScene.MIDDLE);
    guard.setAiDisabled(true);
    guard.setHeadYaw(EAST);
    shoot(context, player, Round.RIFLE);
    context.waitAndRun(
        FirearmTestSupport.FLIGHT_TICKS,
        () -> {
          context.assertFalse(
              HeistWatchers.alertedTo(guard, player),
              "A guard who only hears a plain rifle round should not know who fired it");
          shoot(context, player, Round.TRACER_RIFLE);
          when(
              context,
              FirearmTestSupport.FLIGHT_TICKS,
              () -> HeistWatchers.alertedTo(guard, player),
              "A guard who sees a tracer's path should be alerted to the player who fired it",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "tracer-source", tickLimit = LIMIT)
  public void aGuardWhoSeesATracerPassLooksForWhereItWasFiredFrom(final TestContext context) {
    final VaultTestRig rig = WatcherScene.rig(context);
    final ServerPlayerEntity player = facingEast(context, BEHIND_THE_GUARD);
    final MobEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, WatcherScene.MIDDLE);
    guard.setAiDisabled(true);
    guard.setHeadYaw(EAST);
    final Vec3d passing = guard.getEyePos().add(1.5, 0.0, 0.0);
    GunEvents.TRACER
        .invoker()
        .flew(
            new GunEvents.Tracer(
                player,
                FirearmTestSupport.loaded(Firearm.CARBINE, Round.TRACER_RIFLE),
                new ItemStack(Gunsmithing.round(Round.TRACER_RIFLE)),
                passing,
                passing.add(1.0, 0.0, 0.0)));
    context.assertTrue(
        HeistWatchers.alertedTo(guard, player), "The guard should be alerted by the path");
    context.assertEquals(
        HeistWatchers.CHANNEL.lastSighting(Watcher.of(guard), player).orElseThrow().at(),
        player.getEyePos(),
        "where the guard looks for the shooter");
    rig.finish(player);
  }

  private static void shoot(
      final TestContext context, final ServerPlayerEntity player, final Round round) {
    player.setStackInHand(Hand.MAIN_HAND, FirearmTestSupport.loaded(Firearm.CARBINE, round));
    context.assertEquals(
        GunShooting.fire(context.getWorld(), player, Hand.MAIN_HAND, 0.0F, null),
        GunShooting.Outcome.FIRED,
        "the outcome of firing a " + round.id());
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-flashlight", tickLimit = LIMIT)
  public void aFlashlightBlindsAGuardOnlyOnceItIsSwitchedOn(final TestContext context) {
    final VaultTestRig rig = WatcherScene.rig(context);
    final ServerPlayerEntity player = facingEast(context, WatcherScene.LEFT);
    final MobEntity guard =
        WatcherScene.guard(context, rig, VaultEnemies.TURNKEY, WatcherScene.FACING_THE_MIDDLE);
    player.setStackInHand(Hand.MAIN_HAND, with(player, Firearm.SERVICE_PISTOL, GunMod.FLASHLIGHT));
    context.waitAndRun(
        A_FEW_REPORTS,
        () -> {
          context.assertFalse(Stuns.isBlind(guard), "A light that is off blinds nobody");
          context.assertTrue(GunLight.turn(player, Hand.MAIN_HAND, true), "The light turns on");
          when(
              context,
              A_FEW_REPORTS,
              () -> Stuns.isBlind(guard),
              "A guard within 8 blocks should be blinded by the light",
              () -> rig.finish(player));
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-flashlight-range", tickLimit = LIMIT)
  public void aFlashlightDoesNotBlindBeyondEightBlocks(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final MobEntity near = guardAbove(context, player, 7.0);
    final MobEntity far = guardAbove(context, player, 9.0);
    GunEvents.LIGHT
        .invoker()
        .lit(
            new GunEvents.Light(
                player,
                Hand.MAIN_HAND,
                with(player, Firearm.SERVICE_PISTOL, GunMod.FLASHLIGHT),
                player.getEyePos(),
                player.getEyePos().add(0.0, 16.0, 0.0),
                null,
                List.of(near, far)));
    context.assertTrue(Stuns.isBlind(near), "A guard 7 blocks away should be blinded");
    context.assertEquals(
        Stuns.blindFor(near), (long) GunBeams.BLIND_TICKS, "ticks the light blinds a guard for");
    context.assertFalse(Stuns.isBlind(far), "A guard 9 blocks away should see on");
    near.discard();
    far.discard();
    ConnectedTestPlayer.leaveWithoutFinishing(context, player);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-flash-hider", tickLimit = LIMIT)
  public void aFlashHiderKeepsTheShotsPlaceFromAFarGuard(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final MobEntity near = guardAbove(context, player, 12.0);
    final MobEntity far = guardAbove(context, player, 24.0);
    FirearmTestSupport.drawThenFire(
        context,
        player,
        with(player, Firearm.CARBINE, GunMod.FLASH_HIDER),
        player::getPos,
        () -> {
          context.assertTrue(heardShot(near), "A guard 12 blocks away should place the shot");
          context.assertFalse(heardShot(far), "A guard 24 blocks away should not place it");
          near.discard();
          far.discard();
          ConnectedTestPlayer.leaveWithoutFinishing(context, player);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-flash-hider-seen", tickLimit = LIMIT)
  public void aGuardWhoSeesTheShooterPlacesAShotWithNoFlash(final TestContext context) {
    context.setTime(NOON);
    final ServerPlayerEntity player = robber(context);
    player.setNoGravity(true);
    player.requestTeleport(player.getX(), player.getY() + CLEAR_OF_THE_PAD, player.getZ());
    final MobEntity watching = guardAbove(context, player, -8.0);
    watching.refreshPositionAndAngles(
        player.getX() + 14.0, watching.getY(), watching.getZ(), WEST, UP_AT_THE_PLAYER);
    watching.setHeadYaw(WEST);
    final MobEntity turned = guardAbove(context, player, -8.0);
    turned.refreshPositionAndAngles(
        player.getX() + 14.0, turned.getY(), turned.getZ() + 1.0, EAST, 0.0f);
    turned.setHeadYaw(EAST);
    context.assertFalse(
        watching.isInRange(player, 16.0) || turned.isInRange(player, 16.0),
        "Both guards should stand more than 16 blocks away");
    fire(player, with(player, Firearm.CARBINE, GunMod.FLASH_HIDER), 32.0);
    context.assertTrue(heardShot(watching), "A guard who sees the shooter should place the shot");
    context.assertFalse(heardShot(turned), "A guard looking away should not place it");
    watching.discard();
    turned.discard();
    ConnectedTestPlayer.leaveWithoutFinishing(context, player);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-vault-noise", tickLimit = LIMIT)
  public void aVaultHeatsUpAtAShotWithNoFlashButCannotPlaceIt(final TestContext context) {
    final VaultTestRig rig = WatcherScene.rig(context);
    guardFacingAway(context, rig, WatcherScene.MIDDLE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, WatcherScene.LEFT)
            .player();
    fire(player, with(player, Firearm.CARBINE, GunMod.FLASH_HIDER), ACROSS_THE_PAD);
    context.assertTrue(
        rig.site().run().band().atLeast(HeatBand.STIRRING), "The vault should hear the shot");
    context.assertTrue(
        VaultNoise.last(context.getWorld(), rig.site()).isEmpty(),
        "The guards should not know where a shot with no flash came from");
    fire(player, FirearmTestSupport.loaded(Firearm.CARBINE), ACROSS_THE_PAD);
    context.assertTrue(
        VaultNoise.last(context.getWorld(), rig.site()).isPresent(),
        "The guards should know where a shot with a flash came from");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-suppressor", tickLimit = LIMIT)
  public void aSuppressorWearsOutOnItsLastShot(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final ItemStack suppressor = new ItemStack(Gunsmithing.mod(GunMod.SUPPRESSOR));
    suppressor.setDamage(suppressor.getMaxDamage() - 1);
    FirearmTestSupport.drawThenFire(
        context,
        player,
        with(player, Firearm.SERVICE_PISTOL, suppressor),
        player::getPos,
        () -> {
          final ItemStack worn = FittedMods.list(player.getMainHandStack()).get("muzzle");
          context.assertTrue(
              worn != null && worn.isOf(Gunsmithing.mod(GunMod.WORN_SUPPRESSOR)),
              "The spent suppressor should be a worn suppressor, not " + worn);
          ConnectedTestPlayer.leaveWithoutFinishing(context, player);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-concealed", tickLimit = LIMIT)
  public void aFoldedGunIsHiddenUntilItIsFiredOrAimed(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final ItemStack folded = with(player, Firearm.SERVICE_PISTOL, GunMod.FOLDING_STOCK);
    player.setStackInHand(Hand.MAIN_HAND, folded);
    context.assertTrue(ConcealedGuns.hides(player, folded), "A folded gun starts hidden");
    context.assertFalse(
        ConcealedGuns.hides(player, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL)),
        "A gun with nothing fitted is never hidden");
    GunfireScene.fire(player, folded, 1.0);
    context.assertFalse(ConcealedGuns.hides(player, folded), "Firing shows the gun");
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    when(
        context,
        A_FEW_REPORTS,
        () -> ConcealedGuns.hides(player, folded),
        "Putting the gun away hides it again",
        () -> {
          player.setStackInHand(Hand.MAIN_HAND, folded);
          GunShooting.aim(player, true);
          when(
              context,
              A_FEW_REPORTS,
              () -> !ConcealedGuns.hides(player, folded),
              "Aiming shows the gun",
              () -> {
                ConnectedTestPlayer.leaveWithoutFinishing(context, player);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "weapon-mod-concealed-late", tickLimit = LIMIT)
  public void aGunFiredBeforeItsStockIsFoldedStaysInTheOpen(final TestContext context) {
    final ServerPlayerEntity player = robber(context);
    final ItemStack pistol = FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL);
    player.setStackInHand(Hand.MAIN_HAND, pistol);
    GunfireScene.fire(player, pistol, 1.0);
    FittedMods.fit(player, pistol, new ItemStack(Gunsmithing.mod(GunMod.FOLDING_STOCK)))
        .orElseThrow();
    context.assertFalse(
        ConcealedGuns.hides(player, pistol), "Folding the stock does not hide a gun just fired");
    ConnectedTestPlayer.leaveWithoutFinishing(context, player);
    context.complete();
  }
}
