package com.grahambartley.heistcraft.gametest.explosive;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.explosive.DetonatorLink;
import com.grahambartley.heistcraft.explosive.ExplosiveBlockRule;
import com.grahambartley.heistcraft.explosive.ExplosiveCloud;
import com.grahambartley.heistcraft.explosive.ExplosiveClouds;
import com.grahambartley.heistcraft.explosive.Explosives;
import com.grahambartley.heistcraft.explosive.Grenade;
import com.grahambartley.heistcraft.explosive.GrenadeBursts;
import com.grahambartley.heistcraft.explosive.GrenadeEntity;
import com.grahambartley.heistcraft.explosive.StickyBombEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.mob.PiglinEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.RaycastContext;

public final class ExplosivesGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "explosives";
  private static final String PVP_OFF_BATCH = "explosives-pvp-off";
  private static final String PVP_ON_BATCH = "explosives-pvp-on";
  private static final int JOIN_PROTECTION_TICKS = 60;
  private static final long PLAYER_READY = JOIN_PROTECTION_TICKS + 2;
  private static final BlockPos CENTRE = new BlockPos(4, 1, 4);
  private static final double NEAR_BOMB = 62.0;
  private static final double FAR_BOMB_STEP = 4.0;

  private static Vec3d centreOf(final TestContext context, final BlockPos relative) {
    return Vec3d.ofCenter(context.getAbsolutePos(relative));
  }

  private static GrenadeEntity grenade(
      final TestContext context, final Grenade kind, final BlockPos at, final int fuse) {
    final PlayerEntity thrower = context.createMockPlayer(GameMode.SURVIVAL);
    final GrenadeEntity grenade =
        GrenadeEntity.thrown(
            context.getWorld(), thrower, new ItemStack(Explosives.grenade(kind)), fuse);
    final Vec3d feet = Vec3d.ofBottomCenter(context.getAbsolutePos(at));
    grenade.setPosition(feet.x, feet.y + 0.1, feet.z);
    grenade.setVelocity(Vec3d.ZERO);
    return grenade;
  }

  private static ZombieEntity stillZombie(final TestContext context, final BlockPos at) {
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, at);
    zombie.setAiDisabled(true);
    return zombie;
  }

  private static StickyBombEntity bomb(
      final TestContext context, final PlayerEntity thrower, final ItemStack one) {
    return StickyBombEntity.thrown(context.getWorld(), thrower, one);
  }

  private static ItemStack linkedBomb(final UUID detonator) {
    final ItemStack bomb = new ItemStack(Explosives.stickyBomb());
    bomb.set(Explosives.linkedDetonator(), detonator);
    return bomb;
  }

  private static void wall(final TestContext context, final BlockPos bottom, final Block block) {
    context.setBlockState(bottom, block);
    context.setBlockState(bottom.up(), block);
    context.setBlockState(bottom.up(2), block);
  }

  private static int lasts(final LivingEntity entity, final RegistryEntry<StatusEffect> effect) {
    final StatusEffectInstance instance = entity.getStatusEffect(effect);
    return instance == null ? 0 : instance.getDuration();
  }

  private static ServerPlayerEntity facingFrom(
      final TestContext context, final String name, final BlockPos at, final Vec3d burst) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context, name).inSurvival().standingAt(context, at).player();
    player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, burst);
    return player;
  }

  private static void hold(final ServerPlayerEntity player, final int ticks) {
    for (int tick = 0; tick < ticks; tick++) {
      player.playerTick();
    }
  }

  private static StickyBombEntity thrownAt(final TestContext context, final Entity target) {
    final StickyBombEntity bomb =
        bomb(context, context.createMockPlayer(GameMode.SURVIVAL), linkedBomb(UUID.randomUUID()));
    final Vec3d start = target.getPos().add(-2.5, 0.3, 0.0);
    bomb.setPosition(start.x, start.y, start.z);
    bomb.setVelocity(0.6, 0.0, 0.0);
    context.getWorld().spawnEntity(bomb);
    return bomb;
  }

  private static boolean previousPvp = true;

  @BeforeBatch(batchId = PVP_OFF_BATCH)
  public void pvpOff(final ServerWorld world) {
    previousPvp = world.getServer().isPvpEnabled();
    world.getServer().setPvpEnabled(false);
  }

  @AfterBatch(batchId = PVP_OFF_BATCH)
  public void pvpOffDone(final ServerWorld world) {
    world.getServer().setPvpEnabled(previousPvp);
  }

  @BeforeBatch(batchId = PVP_ON_BATCH)
  public void pvpOn(final ServerWorld world) {
    previousPvp = world.getServer().isPvpEnabled();
    world.getServer().setPvpEnabled(true);
  }

  @AfterBatch(batchId = PVP_ON_BATCH)
  public void pvpOnDone(final ServerWorld world) {
    world.getServer().setPvpEnabled(previousPvp);
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-fuse", tickLimit = 20)
  public void aFragBurstsOnTheTickItsFuseRunsOutAndBreaksBlocksOutsideAWard(
      final TestContext context) {
    final BlockPos crate = CENTRE.east();
    context.setBlockState(crate, Blocks.DIRT);
    final int fuse = Grenade.FRAG.fuseTicks();
    final GrenadeEntity grenade = grenade(context, Grenade.FRAG, CENTRE, fuse);
    for (int tick = 1; tick < fuse; tick++) {
      grenade.tick();
    }
    context.assertFalse(grenade.isRemoved(), "The frag should not burst a tick before its fuse");
    context.expectBlock(Blocks.DIRT, crate);
    grenade.tick();
    context.assertTrue(grenade.isRemoved(), "The frag should burst on the tick its fuse runs out");
    context.expectBlock(Blocks.AIR, crate);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-ward", tickLimit = 40)
  public void aFragInsideAWardBreaksNothingAndRaisesAlarm(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final BlockPos crate = VaultTestRig.INSIDE.east();
    context.setBlockState(crate, Blocks.DIRT);
    final GrenadeEntity source = grenade(context, Grenade.FRAG, VaultTestRig.INSIDE, 1000);
    GrenadeBursts.burst(
        Grenade.FRAG, context.getWorld(), centreOf(context, VaultTestRig.INSIDE), source, null);
    context.expectBlock(Blocks.DIRT, crate);
    rig.assertSealed();
    context.assertTrue(
        rig.site().run().band() == HeatBand.ALARM, "A frag in a vault should raise alarm");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void shrapnelHurtsACreatureInTheOpenAndSparesOneBehindAWall(final TestContext context) {
    final PigEntity open = context.spawnEntity(EntityType.PIG, CENTRE.east(3));
    final PigEntity covered = context.spawnEntity(EntityType.PIG, CENTRE.west(3));
    final PigEntity distant = context.spawnEntity(EntityType.PIG, new BlockPos(8, 1, 0));
    for (final PigEntity pig : List.of(open, covered, distant)) {
      pig.setAiDisabled(true);
    }
    wall(context, CENTRE.west(1), Blocks.STONE);
    final Vec3d burst = centreOf(context, CENTRE).add(0.0, 0.5, 0.0);
    final Vec3d distantCentre = distant.getBoundingBox().getCenter();
    context.assertTrue(
        distantCentre.distanceTo(burst) > 5.5
            && context
                    .getWorld()
                    .raycast(
                        new RaycastContext(
                            burst,
                            distantCentre,
                            RaycastContext.ShapeType.COLLIDER,
                            RaycastContext.FluidHandling.NONE,
                            distant))
                    .getType()
                == HitResult.Type.MISS,
        "The distant pig should be in clear sight and past 5 blocks");
    final GrenadeEntity source = grenade(context, Grenade.FRAG, CENTRE, 1000);
    GrenadeBursts.shrapnel(context.getWorld(), burst, source, null);
    context.assertTrue(
        open.getHealth() == open.getMaxHealth() - 4.0f,
        "Shrapnel should take 4 health from an unarmoured pig in the open, left "
            + open.getHealth());
    context.assertTrue(
        covered.getHealth() == covered.getMaxHealth(), "A wall should stop the shrapnel");
    context.assertTrue(
        distant.getHealth() == distant.getMaxHealth(), "Shrapnel should not reach past 5 blocks");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFlashBlindsAMobThatSeesItThroughAirOrGlassAndSparesOneBehindStone(
      final TestContext context) {
    final ZombieEntity open = stillZombie(context, CENTRE.east(3));
    final ZombieEntity glazed = stillZombie(context, CENTRE.north(3));
    final ZombieEntity hidden = stillZombie(context, CENTRE.west(3));
    wall(context, CENTRE.north(), Blocks.GLASS);
    wall(context, CENTRE.west(), Blocks.STONE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, CENTRE.south(3))
            .player();
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        centreOf(context, CENTRE).add(0.0, 0.5, 0.0),
        grenade(context, Grenade.FLASHBANG, CENTRE, 1000),
        null);
    for (final ZombieEntity zombie : List.of(open, glazed, hidden)) {
      zombie.setTarget(player);
    }
    context.assertTrue(
        Stuns.blindFor(open) == 80,
        "A zombie in sight of the flash should be blind for 80 ticks, not " + Stuns.blindFor(open));
    context.assertTrue(open.getTarget() == null, "A blinded zombie should not take a target");
    context.assertTrue(Stuns.isBlind(glazed), "Glass should not shield a zombie from the flash");
    context.assertFalse(Stuns.isBlind(hidden), "Stone should shield a zombie from the flash");
    context.assertTrue(hidden.getTarget() == player, "A zombie that saw nothing still targets");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void smokeHidesACreatureOnTheFarSide(final TestContext context) {
    final ZombieEntity looker = stillZombie(context, new BlockPos(0, 1, 4));
    final ZombieEntity target = stillZombie(context, new BlockPos(8, 1, 4));
    final ServerWorld world = context.getWorld();
    context.assertTrue(looker.canSee(target), "The zombies should see each other in clear air");
    final ExplosiveCloud smoke =
        ExplosiveClouds.open(
            world, ExplosiveCloud.Kind.SMOKE, centreOf(context, CENTRE).add(0.0, 1.0, 0.0), null);
    final boolean hidden = !looker.canSee(target);
    ExplosiveClouds.close(world, smoke);
    context.assertTrue(hidden, "Smoke between them should block sight");
    context.assertTrue(looker.canSee(target), "Sight should return once the smoke is gone");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void anOpenSleepGasCloudPutsAMobInsideToSleep(final TestContext context) {
    final ZombieEntity zombie = stillZombie(context, CENTRE);
    final ServerWorld world = context.getWorld();
    final ExplosiveCloud gas =
        ExplosiveClouds.open(world, ExplosiveCloud.Kind.SLEEP_GAS, zombie.getEyePos(), null);
    TestWaits.when(
        context,
        5,
        () -> Stuns.isAsleep(zombie),
        "A zombie in sleep gas should fall asleep",
        () -> {
          ExplosiveClouds.close(world, gas);
          zombie.setTarget(context.createMockPlayer(GameMode.SURVIVAL));
          context.assertTrue(zombie.getTarget() == null, "A sleeping zombie takes no target");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void sleepGasSleepsAMobForAMinuteAndSlowsAndBlindsAPlayerForFiveSeconds(
      final TestContext context) {
    final ZombieEntity zombie = stillZombie(context, CENTRE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE.east()).player();
    final ServerWorld world = context.getWorld();
    final ExplosiveCloud gas =
        ExplosiveCloud.opened(
            ExplosiveCloud.Kind.SLEEP_GAS, zombie.getEyePos(), world.getTime(), null);
    ExplosiveClouds.affect(world, gas, zombie);
    ExplosiveClouds.affect(world, gas, player);
    context.assertTrue(
        Stuns.asleepFor(zombie) == 1200,
        "Sleep gas should sleep a zombie for 1200 ticks, not " + Stuns.asleepFor(zombie));
    context.assertTrue(
        lasts(player, StatusEffects.BLINDNESS) == 100
            && lasts(player, StatusEffects.SLOWNESS) == 100,
        "Sleep gas should give a player 100 ticks of Blindness and Slowness");
    context.expectEntityHasEffect(player, StatusEffects.SLOWNESS, 3);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void sleepGasNeverSleepsABoss(final TestContext context) {
    final WardenEntity warden = context.spawnEntity(EntityType.WARDEN, CENTRE);
    warden.setAiDisabled(true);
    final ExplosiveCloud gas =
        ExplosiveCloud.opened(
            ExplosiveCloud.Kind.SLEEP_GAS, warden.getEyePos(), context.getWorld().getTime(), null);
    ExplosiveClouds.affect(context.getWorld(), gas, warden);
    context.assertFalse(Stuns.isAsleep(warden), "A warden is a boss and should stay awake");
    warden.discard();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_OFF_BATCH, tickLimit = 20)
  public void withPvpOffAFlashSparesOtherPlayersButNotTheThrower(final TestContext context) {
    final Vec3d burst = centreOf(context, CENTRE).add(0.0, 0.5, 0.0);
    final ServerPlayerEntity thrower = facingFrom(context, "thrower", CENTRE.east(3), burst);
    final ServerPlayerEntity other = facingFrom(context, "other", CENTRE.west(3), burst);
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        burst,
        grenade(context, Grenade.FLASHBANG, CENTRE, 1000),
        thrower);
    context.assertTrue(
        thrower.hasStatusEffect(StatusEffects.BLINDNESS),
        "A thrower facing their flash is blinded");
    context.assertFalse(
        other.hasStatusEffect(StatusEffects.BLINDNESS), "With PvP off, a flash spares others");
    ConnectedTestPlayer.leaveWithoutFinishing(context, other);
    ConnectedTestPlayer.finish(context, thrower);
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_OFF_BATCH, tickLimit = 20)
  public void withPvpOffSleepGasSparesOtherPlayersButNotTheThrower(final TestContext context) {
    final ServerPlayerEntity thrower =
        ConnectedTestPlayer.join(context, "thrower")
            .inSurvival()
            .standingAt(context, CENTRE.east())
            .player();
    final ServerPlayerEntity other =
        ConnectedTestPlayer.join(context, "other")
            .inSurvival()
            .standingAt(context, CENTRE.west())
            .player();
    final ExplosiveCloud gas =
        ExplosiveCloud.opened(
            ExplosiveCloud.Kind.SLEEP_GAS,
            centreOf(context, CENTRE),
            context.getWorld().getTime(),
            thrower.getUuid());
    ExplosiveClouds.affect(context.getWorld(), gas, thrower);
    ExplosiveClouds.affect(context.getWorld(), gas, other);
    context.assertTrue(
        thrower.hasStatusEffect(StatusEffects.SLOWNESS), "A thrower in their own gas is slowed");
    context.assertFalse(
        other.hasStatusEffect(StatusEffects.SLOWNESS), "With PvP off, gas spares others");
    ConnectedTestPlayer.leaveWithoutFinishing(context, other);
    ConnectedTestPlayer.finish(context, thrower);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aStickyBombHoldsTheBlockItHitsAndFallsWhenTheBlockBreaks(final TestContext context) {
    final BlockPos target = CENTRE.up();
    context.setBlockState(target, Blocks.STONE);
    for (int x = 0; x <= 4; x++) {
      context.setBlockState(new BlockPos(x, 0, CENTRE.getZ()), Blocks.STONE);
    }
    final StickyBombEntity bomb =
        bomb(
            context,
            context.createMockPlayer(GameMode.SURVIVAL),
            new ItemStack(Explosives.stickyBomb()));
    final Vec3d start = centreOf(context, target).add(-2.0, 0.0, 0.0);
    bomb.setPosition(start.x, start.y, start.z);
    bomb.setVelocity(0.6, 0.0, 0.0);
    context.getWorld().spawnEntity(bomb);
    final BlockPos held = context.getAbsolutePos(target);
    final int floor = context.getAbsolutePos(CENTRE.down()).getY();
    TestWaits.when(
        context,
        30,
        bomb::stuck,
        "A sticky bomb should stick to the block it hits",
        () -> {
          context.assertTrue(
              bomb.stuckBlock().orElseThrow().equals(held),
              "The bomb should hold on to the block it hit");
          final Vec3d stuckAt = bomb.getPos();
          context.waitAndRun(
              5,
              () -> {
                context.assertTrue(bomb.getPos().equals(stuckAt), "A stuck bomb should not move");
                context.setBlockState(target, Blocks.AIR);
                TestWaits.when(
                    context,
                    30,
                    () -> bomb.stuckBlock().filter(pos -> pos.getY() == floor).isPresent(),
                    "A bomb whose block breaks should fall and stick to the floor",
                    () -> {
                      bomb.discard();
                      context.complete();
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aStickyBombFallsWhenWaterTakesThePlaceOfItsBlock(final TestContext context) {
    final BlockPos target = CENTRE.up();
    context.setBlockState(target, Blocks.STONE);
    final StickyBombEntity bomb =
        bomb(
            context,
            context.createMockPlayer(GameMode.SURVIVAL),
            new ItemStack(Explosives.stickyBomb()));
    final Vec3d start = centreOf(context, target).add(-2.0, 0.0, 0.0);
    bomb.setPosition(start.x, start.y, start.z);
    bomb.setVelocity(0.6, 0.0, 0.0);
    context.getWorld().spawnEntity(bomb);
    TestWaits.when(
        context,
        30,
        bomb::stuck,
        "A sticky bomb should stick to the block it hits",
        () -> {
          context.setBlockState(target, Blocks.WATER);
          context.waitAndRun(
              1,
              () -> {
                context.assertTrue(
                    bomb.stuckBlock().isEmpty() && !bomb.hasNoGravity(),
                    "A bomb whose block turns to water should fall loose");
                bomb.discard();
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aStickyBombRidesTheMinecartItHits(final TestContext context) {
    final MinecartEntity cart = context.spawnEntity(EntityType.MINECART, CENTRE.east(2));
    final StickyBombEntity bomb =
        bomb(
            context,
            context.createMockPlayer(GameMode.SURVIVAL),
            new ItemStack(Explosives.stickyBomb()));
    final Vec3d start = cart.getPos().add(-2.5, 0.3, 0.0);
    bomb.setPosition(start.x, start.y, start.z);
    bomb.setVelocity(0.6, 0.0, 0.0);
    context.getWorld().spawnEntity(bomb);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().isPresent(),
        "A sticky bomb should stick to the minecart it hits",
        () -> {
          final double apart = bomb.getPos().distanceTo(cart.getPos());
          final Vec3d stuckAt = bomb.getPos();
          cart.setPosition(cart.getX(), cart.getY(), cart.getZ() + 2.0);
          context.waitAndRun(
              2,
              () -> {
                final double now = bomb.getPos().distanceTo(cart.getPos());
                context.assertTrue(
                    Math.abs(now - apart) < 0.01,
                    "The bomb should stay on the cart, " + apart + " then " + now + " away");
                context.assertTrue(
                    bomb.getPos().distanceTo(stuckAt) > 1.0, "The bomb should move with the cart");
                bomb.discard();
                cart.discard();
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aStickyBombOnAPigTurnsWithIt(final TestContext context) {
    final PigEntity pig = context.spawnEntity(EntityType.PIG, CENTRE.east(2));
    pig.setAiDisabled(true);
    turn(pig, 0.0f);
    final StickyBombEntity bomb = thrownAt(context, pig);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().isPresent(),
        "A sticky bomb should stick to the pig it hits",
        () -> {
          final Vec3d before = bomb.getPos().subtract(pig.getPos());
          final Vec3d facingBefore = pig.getRotationVector(0.0f, pig.getBodyYaw());
          turn(pig, 90.0f);
          context.waitAndRun(
              2,
              () -> {
                final Vec3d after = bomb.getPos().subtract(pig.getPos());
                final Vec3d facingAfter = pig.getRotationVector(0.0f, pig.getBodyYaw());
                context.assertTrue(
                    Math.abs(along(facingAfter, after) - along(facingBefore, before)) < 0.01
                        && Math.abs(across(facingAfter, after) - across(facingBefore, before))
                            < 0.01
                        && Math.abs(after.y - before.y) < 0.01,
                    "The bomb should keep its place on the pig as it turns");
                context.assertTrue(
                    after.subtract(before).horizontalLength() > 0.3,
                    "The bomb should swing round with the pig");
                bomb.discard();
                pig.discard();
                context.complete();
              });
        });
  }

  private static void turn(final LivingEntity entity, final float yaw) {
    entity.setYaw(yaw);
    entity.setBodyYaw(yaw);
    entity.setHeadYaw(yaw);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void aStickyBombOnAPigFollowsItsBodyNotItsHead(final TestContext context) {
    final PigEntity pig = context.spawnEntity(EntityType.PIG, CENTRE.east(2));
    pig.setAiDisabled(true);
    turn(pig, 0.0f);
    final StickyBombEntity bomb = thrownAt(context, pig);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().isPresent(),
        "A sticky bomb should stick to the pig it hits",
        () -> {
          final Vec3d before = bomb.getPos().subtract(pig.getPos());
          pig.setYaw(60.0f);
          pig.setHeadYaw(60.0f);
          context.waitAndRun(
              1,
              () -> {
                final Vec3d after = bomb.getPos().subtract(pig.getPos());
                context.assertTrue(
                    after.subtract(before).length() < 0.01,
                    "Turning only the pig's head should leave the bomb where it is on the body");
                bomb.discard();
                pig.discard();
                context.complete();
              });
        });
  }

  private static double along(final Vec3d facing, final Vec3d offset) {
    return facing.x * offset.x + facing.z * offset.z;
  }

  private static double across(final Vec3d facing, final Vec3d offset) {
    return facing.x * offset.z - facing.z * offset.x;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aStickyBombSticksToABoat(final TestContext context) {
    final BoatEntity boat = context.spawnEntity(EntityType.BOAT, CENTRE.east(2));
    final StickyBombEntity bomb = thrownAt(context, boat);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().filter(boat.getUuid()::equals).isPresent(),
        "A sticky bomb should stick to the boat it hits",
        () -> {
          bomb.discard();
          boat.discard();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aStuckStickyBombKeepsItsLinkHostAndPlaceThroughASave(final TestContext context) {
    final PigEntity pig = context.spawnEntity(EntityType.PIG, CENTRE.east(2));
    pig.setAiDisabled(true);
    pig.setYaw(30.0f);
    final StickyBombEntity bomb = thrownAt(context, pig);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().isPresent(),
        "A sticky bomb should stick to the pig it hits",
        () -> {
          final StickyBombEntity loaded =
              new StickyBombEntity(Explosives.stickyBombEntity(), context.getWorld());
          loaded.readNbt(bomb.writeNbt(new NbtCompound()));
          context.assertTrue(
              loaded.detonator().equals(bomb.detonator()) && loaded.detonator().isPresent(),
              "The saved bomb should keep its detonator link");
          context.assertTrue(
              loaded.host().equals(bomb.host()), "The saved bomb should keep its host");
          context.assertTrue(loaded.hasNoGravity(), "A saved stuck bomb should not fall");
          loaded.tick();
          context.assertTrue(
              loaded.getPos().distanceTo(bomb.getPos()) < 0.001,
              "The saved bomb should sit on the same spot of its host");
          bomb.discard();
          pig.discard();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aGrenadeComesToRestOnTheFloorAndKeepsItsFuseThroughASave(final TestContext context) {
    context.setBlockState(CENTRE.down(), Blocks.STONE);
    final GrenadeEntity grenade = grenade(context, Grenade.SMOKE, CENTRE, 10_000);
    grenade.setPosition(grenade.getX(), grenade.getY() + 1.0, grenade.getZ());
    for (int tick = 0; tick < 40; tick++) {
      grenade.tick();
    }
    final double floor = context.getAbsolutePos(CENTRE).getY();
    context.assertTrue(
        grenade.getVelocity().equals(Vec3d.ZERO) && Math.abs(grenade.getY() - floor) < 0.05,
        "A dropped grenade should come to rest on the floor, at "
            + grenade.getPos()
            + " moving "
            + grenade.getVelocity());
    final NbtCompound saved = grenade.writeNbt(new NbtCompound());
    final GrenadeEntity loaded = new GrenadeEntity(Explosives.grenadeEntity(), context.getWorld());
    loaded.readNbt(saved);
    final NbtCompound again = loaded.writeNbt(new NbtCompound());
    context.assertTrue(
        saved.getInt("fuse") == 10_000 - 40 && again.getInt("fuse") == saved.getInt("fuse"),
        "The fuse left should survive a save");
    context.assertTrue(
        saved.getBoolean("resting") && again.getBoolean("resting"),
        "A resting grenade should stay at rest through a save");
    context.assertTrue(
        loaded.grenade().filter(Grenade.SMOKE::equals).isPresent(),
        "The saved grenade should keep its kind");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void anUnlinkedStickyBombCannotBeThrown(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ItemStack bombs = new ItemStack(Explosives.stickyBomb(), 2);
    player.setStackInHand(Hand.MAIN_HAND, bombs);
    final boolean refused =
        !bombs.use(context.getWorld(), player, Hand.MAIN_HAND).getResult().isAccepted();
    context.assertTrue(
        refused && !player.isUsingItem() && bombs.getCount() == 2,
        "An unlinked sticky bomb should not be readied or thrown");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void sneakUsingTheDetonatorLinksUpToFiveBombs(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ItemStack detonator = new ItemStack(Explosives.detonator());
    player.setStackInHand(Hand.MAIN_HAND, detonator);
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Explosives.stickyBomb(), 7));
    player.setSneaking(true);
    detonator.use(context.getWorld(), player, Hand.MAIN_HAND);
    final DetonatorLink link = detonator.get(Explosives.detonatorLink());
    context.assertTrue(link != null && link.linked() == 5, "The detonator should link 5 bombs");
    final ItemStack left = player.getOffHandStack();
    context.assertTrue(
        left.getCount() == 2 && left.get(Explosives.linkedDetonator()) == null,
        "Two bombs past the fifth should stay unlinked in hand");
    int linked = 0;
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      final ItemStack stack = player.getInventory().getStack(slot);
      if (stack.isOf(Explosives.stickyBomb())
          && link.id().equals(stack.get(Explosives.linkedDetonator()))) {
        linked += stack.getCount();
      }
    }
    context.assertTrue(linked == 5, "Five linked bombs should be in the inventory, not " + linked);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void sneakUsingBombsWithTheDetonatorInTheOtherHandLinksThem(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ServerWorld world = context.getWorld();
    final ItemStack bombs = new ItemStack(Explosives.stickyBomb(), 3);
    final ItemStack detonator = new ItemStack(Explosives.detonator());
    player.setStackInHand(Hand.MAIN_HAND, bombs);
    player.setStackInHand(Hand.OFF_HAND, detonator);
    player.setSneaking(true);
    context.assertTrue(
        bombs.use(world, player, Hand.MAIN_HAND).getResult() == ActionResult.PASS
            && !player.isUsingItem(),
        "Sticky bombs should pass the use on to a detonator in the other hand");
    detonator.use(world, player, Hand.OFF_HAND);
    final DetonatorLink link = detonator.get(Explosives.detonatorLink());
    context.assertTrue(
        link != null
            && link.linked() == 3
            && link.id().equals(player.getMainHandStack().get(Explosives.linkedDetonator())),
        "The detonator in the off hand should link the bombs in the main hand");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void sneakUsingTheDetonatorWithSomethingElseInHandLeavesItAsItWas(
      final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ItemStack detonator = new ItemStack(Explosives.detonator());
    detonator.set(Explosives.detonatorLink(), DetonatorLink.fresh());
    final DetonatorLink before = detonator.get(Explosives.detonatorLink());
    player.setStackInHand(Hand.MAIN_HAND, detonator);
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.COMPASS));
    player.setSneaking(true);
    detonator.use(context.getWorld(), player, Hand.MAIN_HAND);
    context.assertTrue(
        before.equals(detonator.get(Explosives.detonatorLink())),
        "Sneak use with neither bombs nor an empty hand should keep the detonator's link");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void sleepGasPutsOutALitCreeper(final TestContext context) {
    final CreeperEntity creeper = context.spawnEntity(EntityType.CREEPER, CENTRE);
    creeper.setAiDisabled(true);
    creeper.setFuseSpeed(1);
    context.waitAndRun(
        5,
        () -> {
          Stuns.sedate(creeper);
          context.assertTrue(creeper.getFuseSpeed() == -1, "A gassed creeper's fuse should stop");
          context.waitAndRun(
              40,
              () -> {
                context.assertTrue(
                    creeper.isAlive() && Stuns.isAsleep(creeper),
                    "A gassed creeper should sleep instead of exploding");
                creeper.discard();
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void theDetonatorClearsAndRelinksBombsLinkedElsewhere(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ServerWorld world = context.getWorld();
    final ItemStack detonator = new ItemStack(Explosives.detonator());
    final ItemStack bombs = new ItemStack(Explosives.stickyBomb(), 3);
    player.setStackInHand(Hand.MAIN_HAND, detonator);
    player.setStackInHand(Hand.OFF_HAND, bombs);
    player.setSneaking(true);
    detonator.use(world, player, Hand.MAIN_HAND);
    final DetonatorLink first = detonator.get(Explosives.detonatorLink());
    detonator.use(world, player, Hand.MAIN_HAND);
    context.assertTrue(
        detonator.get(Explosives.detonatorLink()).linked() == 3,
        "Linking the same bombs again should change nothing");
    player.setStackInHand(Hand.OFF_HAND, ItemStack.EMPTY);
    detonator.use(world, player, Hand.MAIN_HAND);
    final DetonatorLink cleared = detonator.get(Explosives.detonatorLink());
    context.assertTrue(
        cleared.linked() == 0 && !cleared.id().equals(first.id()),
        "Sneak use with an empty hand should clear the detonator");
    player.setStackInHand(Hand.OFF_HAND, bombs);
    detonator.use(world, player, Hand.MAIN_HAND);
    context.assertTrue(
        cleared.id().equals(bombs.get(Explosives.linkedDetonator()))
            && detonator.get(Explosives.detonatorLink()).linked() == 3,
        "Bombs linked to an old link should relink to the cleared detonator");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-detonator", tickLimit = 20)
  public void theDetonatorFiresOnlyItsOwnBombsWithin64Blocks(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Vec3d inRange = centreOf(context, new BlockPos(0, 5, 4));
    final Vec3d outOfRange = inRange.add(FAR_BOMB_STEP, 0.0, 0.0);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final Vec3d stand = inRange.add(-NEAR_BOMB, 0.0, 0.0);
    player.refreshPositionAndAngles(stand.x, stand.y, stand.z, 0.0f, 0.0f);
    final ItemStack detonator = new ItemStack(Explosives.detonator());
    final DetonatorLink link = new DetonatorLink(UUID.randomUUID(), 3);
    detonator.set(Explosives.detonatorLink(), link);
    player.setStackInHand(Hand.MAIN_HAND, detonator);
    final StickyBombEntity near = bomb(context, player, linkedBomb(link.id()));
    final StickyBombEntity other = bomb(context, player, linkedBomb(UUID.randomUUID()));
    final StickyBombEntity far = bomb(context, player, linkedBomb(link.id()));
    near.setPosition(inRange.x, inRange.y, inRange.z);
    other.setPosition(inRange.x, inRange.y, inRange.z + 2.0);
    far.setPosition(outOfRange.x, outOfRange.y, outOfRange.z);
    for (final StickyBombEntity bomb : List.of(near, other, far)) {
      bomb.setNoGravity(true);
      world.spawnEntity(bomb);
    }
    context.assertTrue(
        near.getPos().distanceTo(player.getPos()) < DetonatorLink.RANGE
            && far.getPos().distanceTo(player.getPos()) > DetonatorLink.RANGE,
        "One linked bomb should be within 64 blocks and one past it");
    detonator.use(world, player, Hand.MAIN_HAND);
    final boolean nearFired = near.isRemoved();
    final boolean otherKept = !other.isRemoved();
    final boolean farKept = !far.isRemoved();
    other.discard();
    far.discard();
    context.assertTrue(nearFired, "A linked bomb in range should go off");
    context.assertTrue(otherKept, "A bomb linked to another detonator should stay");
    context.assertTrue(farKept, "A linked bomb past 64 blocks should stay");
    context.assertTrue(
        detonator.get(Explosives.detonatorLink()).linked() == 2,
        "Firing one bomb should free one slot");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-weak-wall", tickLimit = 60)
  public void aStickyBombOpensAWeakWallInAWardAndBreaksNothingElse(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final BlockPos weak = VaultTestRig.INSIDE.east(2);
    context.setBlockState(weak, Blocks.CRACKED_STONE_BRICKS);
    context.setBlockState(weak.up(), Blocks.CRACKED_STONE_BRICKS);
    context.setBlockState(weak.south(), Blocks.STONE_BRICKS);
    final StickyBombEntity bomb =
        bomb(
            context,
            context.createMockPlayer(GameMode.SURVIVAL),
            new ItemStack(Explosives.stickyBomb()));
    final Vec3d start = centreOf(context, weak).add(-2.0, 0.0, 0.0);
    bomb.setPosition(start.x, start.y, start.z);
    bomb.setVelocity(0.6, 0.0, 0.0);
    context.getWorld().spawnEntity(bomb);
    TestWaits.when(
        context,
        30,
        bomb::stuck,
        "The sticky bomb should stick to the weak wall",
        () -> {
          bomb.fire(context.getWorld(), state -> state.isOf(Blocks.CRACKED_STONE_BRICKS));
          context.expectBlock(Blocks.AIR, weak);
          context.expectBlock(Blocks.AIR, weak.up());
          context.expectBlock(Blocks.STONE_BRICKS, weak.south());
          rig.assertSealed();
          context.assertTrue(
              rig.site().run().band() == HeatBand.ALARM, "The blast should raise alarm");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-rule", tickLimit = 20)
  public void blastsNeverBreakAShellOrSealedDoorAndFollowTheWardSettings(
      final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerWorld world = context.getWorld();
    final VaultSites sites = VaultSites.of(world);
    final BlockPos inside = VaultTestRig.INSIDE.east();
    final BlockPos outside = VaultTestRig.OUTSIDE.east();
    context.setBlockState(inside, Blocks.DIRT);
    context.setBlockState(outside, Blocks.DIRT);
    final ExplosiveBlockRule everything =
        new ExplosiveBlockRule(sites, new GunConfig(100, true, true));
    final ExplosiveBlockRule defaults = new ExplosiveBlockRule(sites, GunConfig.DEFAULT);
    final ExplosiveBlockRule nothing =
        new ExplosiveBlockRule(sites, new GunConfig(100, false, false));
    for (final BlockPos vault :
        List.of(context.getAbsolutePos(VaultTestRig.SHELL), rig.door().origin())) {
      context.assertFalse(
          everything.canDestroyBlock(null, world, vault, world.getBlockState(vault), 3.0f),
          "No setting lets a blast break the vault at " + vault);
    }
    final BlockPos in = context.getAbsolutePos(inside);
    final BlockPos out = context.getAbsolutePos(outside);
    context.assertTrue(
        everything.canDestroyBlock(null, world, in, world.getBlockState(in), 3.0f),
        "With the ward setting on, a blast breaks blocks inside a ward");
    context.assertFalse(
        defaults.canDestroyBlock(null, world, in, world.getBlockState(in), 3.0f),
        "By default a blast breaks nothing inside a ward");
    context.assertTrue(
        defaults.canDestroyBlock(null, world, out, world.getBlockState(out), 3.0f),
        "By default a blast breaks blocks outside a ward");
    context.assertFalse(
        nothing.canDestroyBlock(null, world, out, world.getBlockState(out), 3.0f),
        "With breaking off, a blast breaks nothing outside a ward");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = (int) PLAYER_READY + 20)
  public void aFragCookedPastItsFuseBurstsInHandAndHurtsTheHolder(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final HuskEntity husk = context.spawnEntity(EntityType.HUSK, CENTRE.east(2));
    husk.setAiDisabled(true);
    context.runAtTick(
        PLAYER_READY,
        () -> {
          final ServerWorld world = context.getWorld();
          final ItemStack frags = new ItemStack(Explosives.grenade(Grenade.FRAG), 3);
          player.setStackInHand(Hand.MAIN_HAND, frags);
          frags.use(world, player, Hand.MAIN_HAND);
          hold(player, Grenade.FRAG.fuseTicks() - 1);
          context.assertTrue(
              player.isUsingItem() && frags.getCount() == 3,
              "A frag should still be cooking a tick before its fuse");
          context.assertTrue(
              husk.getHealth() == husk.getMaxHealth()
                  && player.getHealth() == player.getMaxHealth(),
              "Nothing should burst before the fuse runs out");
          hold(player, 1);
          context.assertTrue(
              !player.isUsingItem() && frags.getCount() == 2,
              "The cooked frag should burst and be spent on the tick its fuse runs out");
          context.assertTrue(
              husk.getHealth() < husk.getMaxHealth(), "A frag that bursts in hand hurts nearby");
          context.assertTrue(
              player.getHealth() < player.getMaxHealth(),
              "A frag that bursts in hand hurts its holder");
          husk.discard();
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aGrenadeThrownAtTheBestAngleLandsInsideTheTwentyFourthBlock(
      final TestContext context) {
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity thrower =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final Vec3d feet = Vec3d.ofBottomCenter(context.getAbsolutePos(CENTRE)).add(0.0, 200.0, 0.0);
    final ItemStack smokes = new ItemStack(Explosives.grenade(Grenade.SMOKE), 64);
    thrower.setStackInHand(Hand.MAIN_HAND, smokes);
    double farthest = 0.0;
    for (int pitch = -60; pitch <= -20; pitch++) {
      thrower.refreshPositionAndAngles(feet.x, feet.y, feet.z, 0.0f, pitch);
      thrower.setVelocity(Vec3d.ZERO);
      smokes.use(world, thrower, Hand.MAIN_HAND);
      thrower.stopUsingItem();
      final List<GrenadeEntity> thrown =
          world.getEntitiesByClass(
              GrenadeEntity.class, thrower.getBoundingBox().expand(3.0), Entity::isAlive);
      context.assertTrue(thrown.size() == 1, "Releasing use should throw one grenade");
      final GrenadeEntity launched = thrown.get(0);
      final GrenadeEntity flight =
          GrenadeEntity.thrown(world, thrower, launched.getStack().copy(), 10_000);
      flight.setPosition(launched.getPos());
      flight.setVelocity(launched.getVelocity());
      launched.discard();
      final Vec3d from = flight.getPos();
      int ticks = 0;
      while (flight.getY() > feet.y && ticks < 200) {
        flight.tick();
        ticks++;
      }
      farthest = Math.max(farthest, flight.getPos().subtract(from).horizontalLength());
    }
    context.assertTrue(
        smokes.getCount() == 64 - 41, "Each release should use one grenade, " + smokes.getCount());
    context.assertTrue(
        farthest > 23.0 && farthest <= 24.0,
        "The best throw should land inside the 24th block, went " + farthest);
    ConnectedTestPlayer.finish(context, thrower);
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-ward-flash", tickLimit = 40)
  public void aFlashInsideAWardRaisesAlarm(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        centreOf(context, VaultTestRig.INSIDE),
        grenade(context, Grenade.FLASHBANG, VaultTestRig.INSIDE, 1000),
        null);
    context.assertTrue(
        rig.site().run().band() == HeatBand.ALARM, "A flash in a vault should raise alarm");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "explosives-ward-quiet", tickLimit = 40)
  public void smokeAndSleepGasInsideAWardRaiseNoHeat(final TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerWorld world = context.getWorld();
    final HeatBand before = rig.site().run().band();
    final Vec3d at = centreOf(context, VaultTestRig.INSIDE);
    final List<ExplosiveCloud> opened = new ArrayList<>();
    for (final Grenade kind : List.of(Grenade.SMOKE, Grenade.SLEEP_GAS)) {
      GrenadeBursts.burst(kind, world, at, grenade(context, kind, VaultTestRig.INSIDE, 1000), null)
          .ifPresent(opened::add);
    }
    context.assertTrue(opened.size() == 2, "Smoke and sleep gas should each open a cloud");
    context.assertTrue(
        rig.site().run().band() == before, "Smoke and sleep gas should not raise the heat");
    opened.forEach(cloud -> ExplosiveClouds.close(world, cloud));
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void smokeOpenedBetweenTwoMobsMakesOneDropItsTarget(final TestContext context) {
    final ZombieEntity looker = stillZombie(context, new BlockPos(0, 1, 4));
    final ZombieEntity target = stillZombie(context, new BlockPos(8, 1, 4));
    final ServerWorld world = context.getWorld();
    looker.setTarget(target);
    context.waitAndRun(
        3,
        () -> {
          context.assertTrue(
              looker.getTarget() == target, "In clear air the zombie should keep its target");
          final ExplosiveCloud smoke =
              ExplosiveClouds.open(
                  world,
                  ExplosiveCloud.Kind.SMOKE,
                  centreOf(context, CENTRE).add(0.0, 1.0, 0.0),
                  null);
          TestWaits.when(
              context,
              3,
              () -> looker.getTarget() == null,
              "Smoke between them should make the zombie drop its target",
              () -> {
                ExplosiveClouds.close(world, smoke);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFlashMakesAPiglinForgetItsAttackTarget(final TestContext context) {
    final PiglinEntity piglin = context.spawnEntity(EntityType.PIGLIN, CENTRE.east(3));
    piglin.setAiDisabled(true);
    final ZombieEntity victim = stillZombie(context, CENTRE.west(3));
    piglin.getBrain().remember(MemoryModuleType.ATTACK_TARGET, victim);
    context.assertTrue(
        piglin.getBrain().hasMemoryModule(MemoryModuleType.ATTACK_TARGET),
        "The piglin should start with an attack target");
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        centreOf(context, CENTRE).add(0.0, 0.5, 0.0),
        grenade(context, Grenade.FLASHBANG, CENTRE, 1000),
        null);
    context.assertFalse(
        piglin.getBrain().hasMemoryModule(MemoryModuleType.ATTACK_TARGET),
        "A flashed piglin should forget its attack target");
    piglin.discard();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aStickyBombFallsOffAHostThatDies(final TestContext context) {
    final PigEntity pig = context.spawnEntity(EntityType.PIG, CENTRE.east(2));
    pig.setAiDisabled(true);
    final StickyBombEntity bomb = thrownAt(context, pig);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().isPresent(),
        "A sticky bomb should stick to the pig it hits",
        () -> {
          pig.kill();
          context.waitAndRun(
              1,
              () -> {
                context.assertTrue(
                    bomb.host().isEmpty() && !bomb.hasNoGravity(),
                    "A bomb should fall loose the tick its host dies");
                bomb.discard();
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void aStickyBombWaitsAMomentForAHostThatIsGoneThenFalls(final TestContext context) {
    final PigEntity pig = context.spawnEntity(EntityType.PIG, CENTRE.east(2));
    pig.setAiDisabled(true);
    final StickyBombEntity bomb = thrownAt(context, pig);
    TestWaits.when(
        context,
        30,
        () -> bomb.host().isPresent(),
        "A sticky bomb should stick to the pig it hits",
        () -> {
          pig.discard();
          context.waitAndRun(
              10,
              () -> {
                context.assertTrue(
                    bomb.host().isPresent(),
                    "A bomb should wait a moment for a host that is only out of sight");
                TestWaits.when(
                    context,
                    15,
                    () -> bomb.host().isEmpty() && !bomb.hasNoGravity(),
                    "A bomb should fall once its host has been gone a second",
                    () -> {
                      bomb.discard();
                      context.complete();
                    });
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void switchingSlotWhileCookingPutsThePinBack(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ServerWorld world = context.getWorld();
    player.getInventory().selectedSlot = 0;
    final ItemStack frags = new ItemStack(Explosives.grenade(Grenade.FRAG), 3);
    player.setStackInHand(Hand.MAIN_HAND, frags);
    frags.use(world, player, Hand.MAIN_HAND);
    hold(player, 10);
    context.assertTrue(player.isUsingItem(), "The frag should be cooking");
    player.getInventory().selectedSlot = 1;
    hold(player, Grenade.FRAG.fuseTicks());
    context.assertFalse(player.isUsingItem(), "Switching slot should stop the cook");
    context.assertTrue(frags.getCount() == 3, "No frag should be spent or thrown");
    context.assertTrue(
        world
            .getEntitiesByClass(GrenadeEntity.class, context.getTestBox().expand(4.0), e -> true)
            .isEmpty(),
        "No grenade should be thrown");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = 20)
  public void withPvpOnAFlashBlindsAnotherPlayerFacingIt(final TestContext context) {
    final Vec3d burst = centreOf(context, CENTRE).add(0.0, 0.5, 0.0);
    final ServerPlayerEntity thrower = facingFrom(context, "thrower", CENTRE.east(3), burst);
    final ServerPlayerEntity other = facingFrom(context, "other", CENTRE.west(3), burst);
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        burst,
        grenade(context, Grenade.FLASHBANG, CENTRE, 1000),
        thrower);
    context.assertTrue(
        other.hasStatusEffect(StatusEffects.BLINDNESS),
        "With PvP on, a flash blinds another player facing it");
    ConnectedTestPlayer.leaveWithoutFinishing(context, other);
    ConnectedTestPlayer.finish(context, thrower);
  }

  @GameTest(templateName = TEMPLATE, batchId = PVP_ON_BATCH, tickLimit = 20)
  public void aFlashSparesATeammateWhenFriendlyFireIsOff(final TestContext context) {
    final Vec3d burst = centreOf(context, CENTRE).add(0.0, 0.5, 0.0);
    final ServerPlayerEntity thrower = facingFrom(context, "thrower", CENTRE.east(3), burst);
    final ServerPlayerEntity mate = facingFrom(context, "mate", CENTRE.west(3), burst);
    final Scoreboard scoreboard = context.getWorld().getScoreboard();
    final Team team = scoreboard.addTeam("flash_mates_" + context.getTick());
    team.setFriendlyFireAllowed(false);
    scoreboard.addScoreHolderToTeam(thrower.getNameForScoreboard(), team);
    scoreboard.addScoreHolderToTeam(mate.getNameForScoreboard(), team);
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        burst,
        grenade(context, Grenade.FLASHBANG, CENTRE, 1000),
        thrower);
    final boolean spared = !mate.hasStatusEffect(StatusEffects.BLINDNESS);
    scoreboard.removeTeam(team);
    context.assertTrue(spared, "A flash should spare a teammate when friendly fire is off");
    ConnectedTestPlayer.leaveWithoutFinishing(context, mate);
    ConnectedTestPlayer.finish(context, thrower);
  }
}
