package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.network.RangedSoundPayload;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import com.grahambartley.heistcraft.stun.Pins;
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
import com.grahambartley.shared.grapple.api.GrapplePull;
import com.grahambartley.shared.grapple.api.Grapples;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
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
  private static final int COOLDOWN = 40;
  private static final int MID_PULL = SETTLED + 6;
  private static final int NETTED_FOR = 100;
  private static final Identifier OTHER_PULL = Identifier.of("heistcraft_gametest", "other");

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
          use(context, player, Hand.MAIN_HAND);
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
          use(context, player, Hand.MAIN_HAND);
          use(context, player, Hand.MAIN_HAND);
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
    final TurnkeyEntity guard = deadGuard(context);
    context.runAtTick(
        SETTLED,
        () -> {
          BodyCarrying.pickUp(player, guard);
          context.assertTrue(BodyCarrying.isCarrying(player), "The player carries the body");
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player, Hand.MAIN_HAND);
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
          use(context, player, Hand.MAIN_HAND);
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
          use(context, player, Hand.MAIN_HAND);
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

  @GameTest(templateName = YARD, batchId = BATCH + "blocked", tickLimit = 60)
  public void aBlockedPullGivesTheUseAndTheCooldownBack(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          fireAt(context, player, LEDGE_24_AWAY);
          context.assertEquals(damage(player), 1, "uses spent at launch");
          closeOff(context, new BlockPos(0, 1, 2), new BlockPos(4, 4, 2));
          closeOff(context, new BlockPos(0, 4, 0), new BlockPos(4, 4, 2));
        });
    context.runAtEveryTick(
        () -> {
          if (context.getTick() <= SETTLED || isPulled(player)) {
            return;
          }
          context.assertTrue(
              context.getTick() < SETTLED + COOLDOWN, "The pull ends before the cooldown would");
          context.assertEquals(damage(player), 0, "uses spent");
          context.assertFalse(isCoolingDown(player), "The hook is ready again");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "dropped", tickLimit = 60)
  public void aHookDroppedInMidPullStillPaysForTheShot(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          fireAt(context, player, LEDGE_24_AWAY);
          player.dropSelectedItem(true);
        });
    context.runAtTick(
        UNDER_A_SECOND,
        () -> {
          final ItemEntity dropped =
              context
                  .getWorld()
                  .getEntitiesByClass(
                      ItemEntity.class,
                      context.getTestBox(),
                      item -> item.getStack().isOf(HeistGear.grapplingHook()))
                  .getFirst();
          context.assertFalse(isPulled(player), "The pull is over");
          context.assertEquals(dropped.getStack().getDamage(), 1, "uses spent");
          dropped.discard();
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "last-use", tickLimit = 60)
  public void theLastUseBreaksTheHookOnceThePullIsOver(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    player.getMainHandStack().setDamage(player.getMainHandStack().getMaxDamage() - 1);
    context.runAtTick(
        SETTLED,
        () -> {
          fireAt(context, player, LEDGE_24_AWAY);
          context.assertFalse(
              player.getMainHandStack().isEmpty(), "The hook holds until the pull is over");
        });
    context.runAtTick(
        UNDER_A_SECOND,
        () -> {
          context.assertFalse(isPulled(player), "The pull is over");
          context.assertTrue(player.getMainHandStack().isEmpty(), "The hook broke");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "off-hand", tickLimit = 60)
  public void aHookInTheOffHandFiresToo(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    player.setStackInHand(Hand.OFF_HAND, player.getMainHandStack().copy());
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STICK));
    context.runAtTick(
        SETTLED,
        () -> {
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player, Hand.OFF_HAND);
          context.assertTrue(isPulled(player), "The hook pulls the player");
          context.assertEquals(player.getOffHandStack().getDamage(), 1, "uses spent");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "pinned", tickLimit = 60)
  public void aNettedPlayerCannotFire(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          Pins.pin(player, NETTED_FOR);
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player, Hand.MAIN_HAND);
          context.assertFalse(isPulled(player), "The net holds the player");
          context.assertEquals(damage(player), 0, "uses spent");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "pinned-mid-pull", tickLimit = 60)
  public void aNetStopsAPull(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(SETTLED, () -> fireAt(context, player, LEDGE_24_AWAY));
    context.runAtTick(
        MID_PULL,
        () -> {
          context.assertTrue(isPulled(player), "The pull is under way");
          Pins.pin(player, NETTED_FOR);
        });
    context.runAtTick(
        MID_PULL + 2,
        () -> {
          context.assertFalse(isPulled(player), "The net ends the pull");
          context.assertFalse(isRiding(player), "The player lets go");
          context.assertEquals(damage(player), 1, "uses spent");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "replaced", tickLimit = 60)
  public void anotherPullTakesOverFromTheHook(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          fireAt(context, player, LEDGE_24_AWAY);
          final BlockPos ledge = context.getAbsolutePos(LEDGE_24_AWAY);
          context.assertTrue(
              Grapples.start(player, GrapplePull.shortOf(OTHER_PULL, ledge, 1.0, 0.2, 40.0)),
              "The other pull starts");
          context.assertEquals(
              Grapples.current(player).orElseThrow().id(), OTHER_PULL, "the pull under way");
          context.assertFalse(isRiding(player), "The player lets go of the hook");
          context.assertEquals(damage(player), 1, "uses spent");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "twice", tickLimit = 60)
  public void aHookThatIsPullingDoesNotFireAgain(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    context.runAtTick(
        SETTLED,
        () -> {
          fireAt(context, player, LEDGE_24_AWAY);
          player.getItemCooldownManager().remove(HeistGear.grapplingHook());
          use(context, player, Hand.MAIN_HAND);
          context.assertEquals(heard(player, KitSoundEvents.HOOK_SHOT), 1L, "shots heard");
          context.assertEquals(heard(player, KitSoundEvents.HOOK_CLANK), 0L, "clanks heard");
          context.assertEquals(damage(player), 1, "uses spent");
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "carrier-mid-pull", tickLimit = 40)
  public void pickingUpABodyStopsAPull(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    final TurnkeyEntity guard = deadGuard(context);
    context.runAtTick(
        SETTLED,
        () -> {
          fireAt(context, player, LEDGE_24_AWAY);
          BodyCarrying.pickUp(player, guard);
          context.assertTrue(BodyCarrying.isCarrying(player), "The player carries the body");
        });
    context.runAtTick(
        SETTLED + 2,
        () -> {
          context.assertFalse(isPulled(player), "The body ends the pull");
          BodyCarrying.putDown(player);
          guard.discard();
          TestPlayers.finish(context, player);
        });
  }

  @GameTest(templateName = YARD, batchId = BATCH + "wire", tickLimit = 40)
  public void aPlayerBusyWithAFibreWireCannotFire(final TestContext context) {
    context.setBlockState(LEDGE_24_AWAY, Blocks.STONE);
    final ServerPlayerEntity player = holdingAHook(context, START);
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(StealthWeapons.fibreWire()));
    final CowEntity cow = context.spawnEntity(EntityType.COW, new BlockPos(3, 2, 2));
    cow.setAiDisabled(true);
    context.runAtTick(
        SETTLED,
        () -> {
          context.assertTrue(
              Garrotting.begin(player, Hand.OFF_HAND, cow), "The wire is round the cow");
          lookAtTopOf(context, player, LEDGE_24_AWAY);
          use(context, player, Hand.MAIN_HAND);
          context.assertFalse(isPulled(player), "The wire holds the player still");
          context.assertEquals(damage(player), 0, "uses spent");
          Garrotting.leave(player);
          cow.discard();
          TestPlayers.finish(context, player);
        });
  }

  private static TurnkeyEntity deadGuard(final TestContext context) {
    final TurnkeyEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, new BlockPos(3, 2, 2));
    guard.setAiDisabled(true);
    guard.damage(guard.getDamageSources().generic(), Float.MAX_VALUE);
    return guard;
  }

  private static void closeOff(final TestContext context, final BlockPos from, final BlockPos to) {
    BlockPos.iterate(from, to).forEach(pos -> context.setBlockState(pos, Blocks.STONE));
  }

  private static void fireAt(
      final TestContext context, final ServerPlayerEntity player, final BlockPos ledge) {
    lookAtTopOf(context, player, ledge);
    use(context, player, Hand.MAIN_HAND);
    context.assertTrue(isPulled(player), "The hook pulls the player");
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

  private static void use(
      final TestContext context, final ServerPlayerEntity player, final Hand hand) {
    player.interactionManager.interactItem(
        player, context.getWorld(), player.getStackInHand(hand), hand);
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
