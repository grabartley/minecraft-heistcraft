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
import com.grahambartley.heistcraft.explosive.HeldThrowItem;
import com.grahambartley.heistcraft.explosive.StickyBombEntity;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class ExplosivesGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "explosives";
  private static final BlockPos CENTRE = new BlockPos(4, 1, 4);
  private static final double NEAR_BOMB = 62.0;
  private static final double FAR_BOMB_STEP = 4.0;

  private static void when(
      final TestContext context,
      final int ticksLeft,
      final BooleanSupplier condition,
      final String failure,
      final Runnable then) {
    if (condition.getAsBoolean()) {
      then.run();
    } else if (ticksLeft <= 0) {
      context.assertTrue(false, failure);
    } else {
      context.waitAndRun(1, () -> when(context, ticksLeft - 1, condition, failure, then));
    }
  }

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

  private static void wall(final TestContext context, final BlockPos bottom) {
    context.setBlockState(bottom, Blocks.STONE);
    context.setBlockState(bottom.up(), Blocks.STONE);
    context.setBlockState(bottom.up(2), Blocks.STONE);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 100)
  public void aFragBurstsWhenItsFuseRunsOutAndBreaksBlocksOutsideAWard(final TestContext context) {
    final BlockPos crate = CENTRE.east();
    context.setBlockState(crate, Blocks.DIRT);
    final GrenadeEntity grenade = grenade(context, Grenade.FRAG, CENTRE, Grenade.FRAG.fuseTicks());
    context.getWorld().spawnEntity(grenade);
    context.waitAndRun(
        Grenade.FRAG.fuseTicks() - 10,
        () -> {
          context.assertTrue(grenade.isAlive(), "The frag should not burst before its fuse");
          context.expectBlock(Blocks.DIRT, crate);
          when(
              context,
              20,
              grenade::isRemoved,
              "The frag should burst when its fuse runs out",
              () -> {
                context.expectBlock(Blocks.AIR, crate);
                context.complete();
              });
        });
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
    open.setAiDisabled(true);
    covered.setAiDisabled(true);
    wall(context, CENTRE.west(1));
    final GrenadeEntity source = grenade(context, Grenade.FRAG, CENTRE, 1000);
    GrenadeBursts.shrapnel(
        context.getWorld(), centreOf(context, CENTRE).add(0.0, 0.5, 0.0), source, null);
    context.assertTrue(
        open.getHealth() == open.getMaxHealth() - GrenadeBursts.SHRAPNEL_DAMAGE,
        "Shrapnel should take 4 health from an unarmoured pig in the open, left "
            + open.getHealth());
    context.assertTrue(
        covered.getHealth() == covered.getMaxHealth(), "A wall should stop the shrapnel");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFlashLeavesAMobInSightUnableToTakeATarget(final TestContext context) {
    final ZombieEntity seen = stillZombie(context, CENTRE.east(3));
    final ZombieEntity hidden = stillZombie(context, CENTRE.west(3));
    wall(context, CENTRE.west(1));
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
    seen.setTarget(player);
    hidden.setTarget(player);
    context.assertTrue(Stuns.blind(seen), "A zombie in sight of the flash should be blinded");
    context.assertTrue(seen.getTarget() == null, "A blinded zombie should not take a target");
    context.assertFalse(Stuns.blind(hidden), "A wall should shield a zombie from the flash");
    context.assertTrue(hidden.getTarget() == player, "A zombie that saw nothing still targets");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aFlashBlindsAPlayerFacingItAndSparesOneLookingAway(final TestContext context) {
    final Vec3d burst = centreOf(context, CENTRE).add(0.0, 0.5, 0.0);
    final ServerPlayerEntity facing =
        ConnectedTestPlayer.join(context, "facing")
            .inSurvival()
            .standingAt(context, CENTRE.east(3))
            .player();
    final ServerPlayerEntity away =
        ConnectedTestPlayer.join(context, "away")
            .inSurvival()
            .standingAt(context, CENTRE.west(3))
            .player();
    facing.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, burst);
    away.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, burst.add(-20.0, 0.0, 0.0));
    GrenadeBursts.burst(
        Grenade.FLASHBANG,
        context.getWorld(),
        burst,
        grenade(context, Grenade.FLASHBANG, CENTRE, 1000),
        null);
    context.assertTrue(
        facing.hasStatusEffect(StatusEffects.BLINDNESS)
            && facing.hasStatusEffect(StatusEffects.NAUSEA),
        "A player facing the flash should get Blindness and Nausea");
    context.assertFalse(
        away.hasStatusEffect(StatusEffects.BLINDNESS), "A player looking away should see fine");
    ConnectedTestPlayer.leaveWithoutFinishing(context, away);
    ConnectedTestPlayer.finish(context, facing);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void smokeHidesACreatureOnTheFarSide(final TestContext context) {
    final ZombieEntity looker = stillZombie(context, new BlockPos(0, 1, 4));
    final ZombieEntity target = stillZombie(context, new BlockPos(8, 1, 4));
    final ServerWorld world = context.getWorld();
    context.assertTrue(looker.canSee(target), "The zombies should see each other in clear air");
    final ExplosiveCloud smoke =
        ExplosiveClouds.open(
            world, ExplosiveCloud.Kind.SMOKE, centreOf(context, CENTRE).add(0.0, 1.0, 0.0));
    final boolean hidden = !looker.canSee(target);
    ExplosiveClouds.close(world, smoke);
    context.assertTrue(hidden, "Smoke between them should block sight");
    context.assertTrue(looker.canSee(target), "Sight should return once the smoke is gone");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void sleepGasPutsAMobToSleep(final TestContext context) {
    final ZombieEntity zombie = stillZombie(context, CENTRE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE.east()).player();
    final ServerWorld world = context.getWorld();
    final ExplosiveCloud gas =
        ExplosiveClouds.open(world, ExplosiveCloud.Kind.SLEEP_GAS, zombie.getEyePos());
    when(
        context,
        5,
        () -> Stuns.asleep(zombie),
        "A zombie in sleep gas should fall asleep",
        () -> {
          ExplosiveClouds.close(world, gas);
          zombie.setTarget(player);
          context.assertTrue(zombie.getTarget() == null, "A sleeping zombie takes no target");
          context.expectEntityHasEffect(player, StatusEffects.BLINDNESS, 0);
          context.expectEntityHasEffect(
              player, StatusEffects.SLOWNESS, ExplosiveClouds.SLOWNESS_IV);
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aStickyBombSticksToTheBlockItHits(final TestContext context) {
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
    when(
        context,
        30,
        bomb::stuck,
        "A sticky bomb should stick to the block it hits",
        () -> {
          context.assertTrue(
              bomb.stuckBlock().orElseThrow().equals(context.getAbsolutePos(target)),
              "The bomb should hold on to the block it hit");
          context.waitAndRun(
              5,
              () -> {
                context.assertTrue(
                    bomb.getVelocity().equals(Vec3d.ZERO), "A stuck bomb should not move");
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
    when(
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
    when(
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

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aGrenadeHeldPastItsFuseBurstsInHand(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, CENTRE).player();
    final ItemStack frags = new ItemStack(Explosives.grenade(Grenade.FRAG), 3);
    player.setStackInHand(Hand.MAIN_HAND, frags);
    final HuskEntity husk = context.spawnEntity(EntityType.HUSK, CENTRE.east(2));
    husk.setAiDisabled(true);
    final int most = frags.getMaxUseTime(player);
    final int justShort = most - (Grenade.FRAG.fuseTicks() - 1);
    frags.getItem().usageTick(context.getWorld(), player, frags, justShort);
    context.assertTrue(frags.getCount() == 3, "A frag should not burst before its fuse");
    context.assertTrue(husk.getHealth() == husk.getMaxHealth(), "Nothing should burst yet");
    frags.getItem().usageTick(context.getWorld(), player, frags, most - Grenade.FRAG.fuseTicks());
    context.assertTrue(frags.getCount() == 2, "The cooked frag should be spent");
    context.assertTrue(
        husk.getHealth() < husk.getMaxHealth(), "A frag that bursts in hand should hurt nearby");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aGrenadeThrownAtTheBestAngleLandsWithin24Blocks(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final PlayerEntity thrower = context.createMockPlayer(GameMode.SURVIVAL);
    final Vec3d feet = Vec3d.ofBottomCenter(context.getAbsolutePos(CENTRE)).add(0.0, 200.0, 0.0);
    double farthest = 0.0;
    for (int pitch = -60; pitch <= -20; pitch++) {
      thrower.refreshPositionAndAngles(feet.x, feet.y, feet.z, 0.0f, pitch);
      thrower.setVelocity(Vec3d.ZERO);
      final GrenadeEntity grenade =
          GrenadeEntity.thrown(
              world, thrower, new ItemStack(Explosives.grenade(Grenade.SMOKE)), 10_000);
      grenade.setVelocity(thrower, pitch, 0.0f, 0.0f, HeldThrowItem.THROW_SPEED, 0.0f);
      final Vec3d from = grenade.getPos();
      int ticks = 0;
      while (grenade.getY() > feet.y && ticks < 200) {
        grenade.tick();
        ticks++;
      }
      farthest = Math.max(farthest, grenade.getPos().subtract(from).horizontalLength());
      grenade.discard();
    }
    context.assertTrue(
        farthest <= 24.0, "A thrown grenade should land within 24 blocks, went " + farthest);
    context.assertTrue(
        farthest >= 22.0, "A thrown grenade should reach close to 24 blocks, went " + farthest);
    context.complete();
  }
}
