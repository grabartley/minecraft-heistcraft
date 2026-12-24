package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.hook.GrapplingHookClips;
import com.grahambartley.heistcraft.vault.kit.hook.GrapplingHooks;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.PlayerClips;
import com.grahambartley.shared.gametest.ReceivedPackets;
import com.grahambartley.shared.gametest.TestPlayerSpec;
import com.grahambartley.shared.gametest.TestPlayers;
import com.grahambartley.shared.grapple.api.GrappleLedge;
import com.grahambartley.shared.grapple.api.Grapples;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class GrapplingHookGameTest implements FabricGameTest {

  private static final String YARD = "heistcraft:hook_yard";
  private static final String BATCH = "grappling-hook-";
  private static final Vec3d START = new Vec3d(2.5, 2.0, 1.3);
  private static final Vec3d A_STEP_BACK = new Vec3d(2.5, 2.0, 1.12);
  private static final BlockPos LEDGE_24_AWAY = new BlockPos(2, 14, 22);
  private static final BlockPos LEDGE_25_AWAY = new BlockPos(2, 14, 23);
  private static final double FARTHER_THAN_THE_HOOK = 30.0;
  private static final int SETTLED = 5;
  private static final int UNDER_A_SECOND = SETTLED + 19;
  private static final int BAG_SLOT = 9;

  @GameTest(templateName = YARD, batchId = BATCH + "stone", tickLimit = 60)
  public void theHookPullsAPlayerOntoALedge24BlocksAwayInUnderASecond(final TestContext context) {
    firesAtALedgeOf(context, Blocks.STONE);
  }

  @GameTest(templateName = YARD, batchId = BATCH + "shell", tickLimit = 60)
  public void aVaultWallIsALedgeLikeAnyOther(final TestContext context) {
    firesAtALedgeOf(context, VaultBlocks.shells().getFirst());
  }

  private static void firesAtALedgeOf(final TestContext context, final Block block) {
    context.setBlockState(LEDGE_24_AWAY, block);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          final double away = lookAtTopOf(context, player, LEDGE_24_AWAY);
          context.assertTrue(away > 23.9 && away <= 24.0, "The edge is 24 blocks away: " + away);
          use(context, player);
          context.assertTrue(isPulled(player), "The hook pulls the player");
          context.assertEquals(heard(player, KitSoundEvents.HOOK_SHOT), 1L, "shots heard");
          context.assertTrue(isRiding(player), "The player holds on to the hook");
          context.assertTrue(isCoolingDown(player), "The hook rests after a shot");
        });
    context.runAtTick(
        UNDER_A_SECOND,
        () -> {
          final Vec3d top = Vec3d.ofBottomCenter(context.getAbsolutePos(LEDGE_24_AWAY.up()));
          context.assertTrue(
              player.getPos().distanceTo(top) < 0.1,
              "The player stands on the ledge, not at " + player.getPos());
          context.assertFalse(isRiding(player), "The player lets go");
          context.assertEquals(damage(player), 1, "uses spent");
          context.assertEquals(player.getHealth(), player.getMaxHealth(), "health");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "too-far", tickLimit = 40)
  public void aLedge25BlocksAwayOnlyClanksAndCostsNothing(final TestContext context) {
    context.setBlockState(LEDGE_25_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, A_STEP_BACK);
    context.runAtTick(
        SETTLED,
        () -> {
          final double away = lookAtTopOf(context, player, LEDGE_25_AWAY);
          context.assertTrue(Math.abs(away - 25.0) < 0.1, "The edge is 25 blocks away: " + away);
          ReceivedPackets.forget(player);
          use(context, player);
          use(context, player);
          context.assertFalse(isPulled(player), "The hook does not reach");
          context.assertEquals(heard(player, KitSoundEvents.HOOK_CLANK), 1L, "clanks heard");
          context.assertEquals(heard(player, KitSoundEvents.HOOK_SHOT), 0L, "shots heard");
          context.assertEquals(damage(player), 0, "uses spent");
          context.assertFalse(isCoolingDown(player), "A miss starts no cooldown");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "carrier", tickLimit = 40)
  public void aPlayerCarryingABodyIsNotPulled(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    final TurnkeyEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, new BlockPos(3, 2, 2));
    guard.setAiDisabled(true);
    guard.damage(guard.getDamageSources().generic(), Float.MAX_VALUE);
    context.runAtTick(
        SETTLED,
        () -> {
          BodyCarrying.pickUp(player, guard);
          context.assertTrue(BodyCarrying.isCarrying(player), "The player carries the body");
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player);
          context.assertFalse(isPulled(player), "Both hands are taken");
          context.assertEquals(damage(player), 0, "uses spent");
          BodyCarrying.putDown(player);
          guard.discard();
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "loot", tickLimit = 40)
  public void aHeavyLootBagSlowsThePull(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          player
              .getInventory()
              .setStack(BAG_SLOT, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_INGOT, 21)));
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player);
          context.assertEquals(
              Grapples.current(player).orElseThrow().topSpeed(), 1.5, "speed with a full bag");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "let-go", tickLimit = 100)
  public void lettingGoHighUpDoesNotHurt(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    final double floor = player.getY();
    final double[] highest = {floor};
    TestPlayers.beforeEachTick(
        player,
        () -> {
          highest[0] = Math.max(highest[0], player.getY());
          if (player.getY() > floor + 7.0) {
            player.setSneaking(true);
          }
        });
    context.runAtTick(
        SETTLED,
        () -> {
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player);
        });
    context.runAtTick(
        80,
        () -> {
          context.assertTrue(highest[0] > floor + 7.0, "The player was let go high up");
          context.assertEquals(player.getY(), floor, "the player is back on the floor");
          context.assertEquals(player.getHealth(), player.getMaxHealth(), "health");
          context.assertEquals(damage(player), 1, "uses spent");
          TestPlayers.finish(context, player);
        });
  }

  private static ServerPlayerEntity holdingAHook(final TestContext context, final Vec3d at) {
    final ServerPlayerEntity player =
        TestPlayers.join(
            context, TestPlayerSpec.at(at).withoutJoinProtection().movingLikeItsClient());
    player.getInventory().clear();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.grapplingHook()));
    return player;
  }

  private static double lookAtTopOf(
      final TestContext context, final ServerPlayerEntity player, final BlockPos block) {
    player.lookAt(EntityAnchor.EYES, Vec3d.of(context.getAbsolutePos(block)).add(0.5, 0.95, 0.0));
    final GrappleLedge ledge = GrappleLedge.lookedAt(player, FARTHER_THAN_THE_HOOK).orElseThrow();
    return player.getBoundingBox().getCenter().distanceTo(ledge.edge());
  }

  private static void use(final TestContext context, final ServerPlayerEntity player) {
    player.interactionManager.interactItem(
        player, context.getWorld(), player.getMainHandStack(), Hand.MAIN_HAND);
  }

  private static boolean isPulled(final ServerPlayerEntity player) {
    return Grapples.current(player)
        .filter(pull -> pull.id().equals(GrapplingHooks.PULL))
        .isPresent();
  }

  private static boolean isRiding(final ServerPlayerEntity player) {
    return PlayerClips.playing(player, ClipChannel.POSE)
        .filter(play -> play.clip().equals(GrapplingHookClips.RIDE))
        .isPresent();
  }

  private static boolean isCoolingDown(final ServerPlayerEntity player) {
    return player.getItemCooldownManager().isCoolingDown(HeistGear.grapplingHook());
  }

  private static int damage(final ServerPlayerEntity player) {
    return player.getMainHandStack().getDamage();
  }

  private static long heard(final ServerPlayerEntity player, final SoundEvent sound) {
    return ReceivedPackets.payloads(player, RangedSoundPayload.class).stream()
        .filter(payload -> payload.sound().equals(sound.getId()))
        .count();
  }
}
