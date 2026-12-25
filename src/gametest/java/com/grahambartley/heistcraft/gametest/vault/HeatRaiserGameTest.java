package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.explosive.ExplosiveCloud;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.explosive.GrenadeEntity;
import com.grahambartley.heistcraft.explosive.StickyBombEntity;
import com.grahambartley.heistcraft.gadget.Gadgets;
import com.grahambartley.heistcraft.gadget.JammerDartEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.alarm.VaultBells;
import com.grahambartley.heistcraft.vault.body.BloodTraces;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.heat.VaultSculkNoise;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public final class HeatRaiserGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "heat-raiser";
  private static final int LIMIT = 60;
  private static final int WAIT = 40;
  private static final int SHORT_SLEEP = 10;
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final BlockPos LAMP = new BlockPos(1, 3, 3);
  private static final BlockPos BELL = new BlockPos(7, 1, 1);
  private static final Vec3d ABOVE_THE_FLOOR = new Vec3d(2.5, 2.5, 2.5);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity exempt(final TestContext context, final String name) {
    return ConnectedTestPlayer.join(context, name).standingAt(context, LEFT).player();
  }

  private static CountingOrderEntity guard(final TestContext context, final VaultTestRig rig) {
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    guard.setAiDisabled(true);
    return guard;
  }

  private static void lookout(final TestContext context, final VaultTestRig rig) {
    final CountingOrderEntity lookout = stationed(context, rig, VaultEnemies.TURNKEY, RIGHT);
    lookout.setAiDisabled(true);
    lookout.setHeadYaw(WatcherScene.FACING_THE_MIDDLE);
  }

  private static void assertRaisedBy(
      final TestContext context, final VaultTestRig rig, final UUID player) {
    context.assertEquals(Optional.of(player), rig.site().run().heatRaisedBy(), "who raised it");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBellringersAlarmIsPutDownToTheThief(final TestContext context) {
    final VaultTestRig rig = rig(context).with(VaultFixture.BELL, BELL);
    final ServerPlayerEntity thief = exempt(context, "thief");
    final ServerWorld world = context.getWorld();
    VaultHeat.add(world, rig.site(), HeatSource.TRIPWIRE.by(thief));
    final CountingOrderEntity ringer = stationed(context, rig, VaultEnemies.BELLRINGER, RIGHT);
    ringer.setAiDisabled(true);
    VaultBells.rung(world, context.getAbsolutePos(BELL), ringer);
    context.assertEquals(HeatBand.ALARM, rig.site().run().band(), "The bell raises alarm");
    assertRaisedBy(context, rig, thief.getUuid());
    rig.finish(thief);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theCrewmateWhoTakesItToAlarmRaisedIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = exempt(context, "first");
    final ServerPlayerEntity last = exempt(context, "last");
    final ServerWorld world = context.getWorld();
    VaultHeat.add(world, rig.site(), HeatSource.TRIPWIRE.by(first));
    VaultHeat.raiseToBand(world, rig.site(), HeatBand.ALARM, HeatSource.BELL_RUNG.by(last));
    assertRaisedBy(context, rig, last.getUuid());
    VaultHeat.raiseToBand(world, rig.site(), HeatBand.ALARM, HeatSource.BELL_RUNG.by(first));
    assertRaisedBy(context, rig, last.getUuid());
    rig.finish(first, last);
  }

  @GameTest(templateName = TEMPLATE, batchId = "heat-raiser-charge", tickLimit = 140)
  public void aChargeIsPutDownToAPlacerWhoHasLeft(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity placer = exempt(context, "placer");
    final ServerWorld world = context.getWorld();
    context.setBlockState(MIDDLE, Blocks.STONE);
    world.spawnEntity(
        BreachingChargeEntity.placedOn(
            world, context.getAbsolutePos(MIDDLE), Direction.UP, placer));
    ConnectedTestPlayer.leaveWithoutFinishing(context, placer);
    when(
        context,
        BreachingChargeEntity.FUSE_TICKS + 30,
        () -> rig.site().run().band() == HeatBand.ALARM,
        "The burst should raise alarm",
        () -> {
          assertRaisedBy(context, rig, placer.getUuid());
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "heat-raiser-bomb", tickLimit = LIMIT)
  public void aBombIsPutDownToAThrowerWhoHasLeft(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thrower = exempt(context, "thrower");
    final StickyBombEntity bomb =
        StickyBombEntity.thrown(
            context.getWorld(), thrower, new ItemStack(Explosives.stickyBomb()));
    ConnectedTestPlayer.leaveWithoutFinishing(context, thrower);
    bomb.fire(context.getWorld());
    assertRaisedBy(context, rig, thrower.getUuid());
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "heat-raiser-flashbang", tickLimit = LIMIT)
  public void aFlashbangIsPutDownToAThrowerWhoHasLeft(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thrower = exempt(context, "thrower");
    final GrenadeEntity grenade =
        GrenadeEntity.thrown(
            context.getWorld(), thrower, new ItemStack(Explosives.grenade(Grenade.FLASHBANG)), 1);
    ConnectedTestPlayer.leaveWithoutFinishing(context, thrower);
    grenade.tick();
    assertRaisedBy(context, rig, thrower.getUuid());
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "heat-raiser-creeper", tickLimit = LIMIT)
  public void aCreepersBlastIsPutDownToTheLastPlayerWhoAddedHeat(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thief = exempt(context, "thief");
    final CreeperEntity creeper = context.spawnEntity(EntityType.CREEPER, MIDDLE);
    creeper.setAiDisabled(true);
    VaultHeat.add(context.getWorld(), rig.site(), HeatSource.TRIPWIRE.by(thief));
    context
        .getWorld()
        .createExplosion(
            creeper,
            creeper.getX(),
            creeper.getY(),
            creeper.getZ(),
            0.1f,
            World.ExplosionSourceType.MOB);
    context.assertEquals(HeatBand.ALARM, rig.site().run().band(), "The blast raises alarm");
    assertRaisedBy(context, rig, thief.getUuid());
    rig.finish(thief);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aThrownItemHeardBySculkIsPutDownToAThrowerWhoHasLeft(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity thrower = exempt(context, "thrower");
    final GrenadeEntity grenade =
        GrenadeEntity.thrown(
            context.getWorld(), thrower, new ItemStack(Explosives.grenade(Grenade.SMOKE)), LIMIT);
    ConnectedTestPlayer.leaveWithoutFinishing(context, thrower);
    VaultSculkNoise.heard(context.getWorld(), context.getAbsolutePos(MIDDLE), grenade);
    assertRaisedBy(context, rig, thrower.getUuid());
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFoundBodyIsPutDownToTheKiller(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity bystander = exempt(context, "bystander");
    final ServerPlayerEntity killer = exempt(context, "killer");
    killer.changeGameMode(GameMode.SURVIVAL);
    final CountingOrderEntity body = guard(context, rig);
    body.damage(killer.getDamageSources().playerAttack(killer), Float.MAX_VALUE);
    ConnectedTestPlayer.leaveWithoutFinishing(context, killer);
    VaultHeat.add(context.getWorld(), rig.site(), HeatSource.TRIPWIRE.by(bystander));
    lookout(context, rig);
    when(
        context,
        WAIT,
        () -> body.body().found(),
        "A guard facing the body should find it",
        () -> {
          assertRaisedBy(context, rig, killer.getUuid());
          rig.finish(bystander);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardsBloodIsPutDownToWhoeverDrewIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity attacker = exempt(context, "attacker");
    BloodTraces.spill(guard(context, rig), attacker);
    assertBloodPutDownTo(context, rig, attacker);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayersBloodDrawnByNoOtherPlayerIsPutDownToThem(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity bleeding = exempt(context, "bleeding");
    BloodTraces.spill(bleeding, guard(context, rig));
    assertBloodPutDownTo(context, rig, bleeding);
  }

  private static void assertBloodPutDownTo(
      final TestContext context, final VaultTestRig rig, final ServerPlayerEntity player) {
    lookout(context, rig);
    when(
        context,
        WAIT,
        () -> rig.site().run().band() == HeatBand.STIRRING,
        "A guard who sees fresh blood should stir the vault",
        () -> {
          assertRaisedBy(context, rig, player.getUuid());
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "heat-raiser-dart", tickLimit = LIMIT)
  public void aLampPutOutByADartIsPutDownToTheShooter(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity shooter = exempt(context, "shooter");
    context.setBlockState(LAMP, Blocks.REDSTONE_LAMP);
    context.setBlockState(LAMP.north(), Blocks.REDSTONE_BLOCK);
    final CountingOrderEntity guard = guard(context, rig);
    guard.lookAt(EntityAnchor.EYES, context.getAbsolute(Vec3d.ofCenter(LAMP)));
    guard.setBodyYaw(guard.getYaw());
    guard.setHeadYaw(guard.getYaw());
    final JammerDartEntity dart = context.spawnEntity(Gadgets.jammerDart(), ABOVE_THE_FLOOR);
    dart.setOwner(shooter);
    dart.setVelocity(0.0, -1.0, 0.0);
    when(
        context,
        WAIT,
        () -> rig.site().run().band() == HeatBand.STIRRING,
        "A guard who sees the lamp go dark should stir the vault",
        () -> {
          assertRaisedBy(context, rig, shooter.getUuid());
          rig.finish(shooter);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGassedGuardBlamesTheThrower(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = guard(context, rig);
    final UUID thrower = UUID.randomUUID();
    ExplosiveClouds.affect(
        context.getWorld(),
        ExplosiveCloud.opened(
            ExplosiveCloud.Kind.SLEEP_GAS,
            guard.getEyePos(),
            context.getWorld().getTime(),
            thrower),
        guard);
    context.assertTrue(Stuns.isAsleep(guard), "The gas puts him to sleep");
    context.assertEquals(Optional.of(thrower), guard.body().hurtBy(), "who he blames");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoWakesPutsItDownToWhoeverDroppedHim(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = guard(context, rig);
    final UUID attacker = UUID.randomUUID();
    guard.body().hurtBy(attacker);
    Stuns.knockOut(guard, SHORT_SLEEP);
    when(
        context,
        WAIT,
        () -> rig.site().run().band() == HeatBand.STIRRING,
        "A guard who wakes should stir the vault",
        () -> {
          assertRaisedBy(context, rig, attacker);
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardOnTheFloorRemembersWhoHurtHimAcrossASave(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = guard(context, rig);
    final UUID attacker = UUID.randomUUID();
    guard.body().hurtBy(attacker);
    Stuns.knockOut(guard, null);
    when(
        context,
        WAIT,
        guard::isLying,
        "A knocked out guard should lie down",
        () -> {
          final CountingOrderEntity reloaded = VaultEnemies.TURNKEY.create(context.getWorld());
          reloaded.readNbt(guard.writeNbt(new NbtCompound()));
          context.assertEquals(
              Optional.of(attacker), reloaded.body().hurtBy(), "who the saved guard blames");
          rig.finish();
        });
  }
}
