package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.TestWaits.when;
import static com.grahambartley.heistcraft.gametest.vault.VaultEnemySupport.stationed;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.body.BodyState;
import com.grahambartley.heistcraft.vault.body.HidingPlace;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.guns.api.GunKeyNames;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;

public final class BodyCarryingGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "body-carrying";
  private static final int LIMIT = 100;
  private static final int SOON = 25;
  private static final int SHORT_SLEEP = 10;
  private static final int LONG_SLEEP = 1000;
  private static final float FACING_THE_MIDDLE = 90.0f;
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final Vec3d FAR_OUT_IN_THE_END = new Vec3d(2000.5, 100.0, 2000.5);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity player(final TestContext context, final BlockPos at) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, at).player();
  }

  private static CountingOrderEntity body(final TestContext context, final VaultTestRig rig) {
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    guard.setAiDisabled(true);
    guard.damage(guard.getDamageSources().generic(), Float.MAX_VALUE);
    return guard;
  }

  private static void sneakAndUse(
      final TestContext context, final ServerPlayerEntity player, final CountingOrderEntity body) {
    player.setSneaking(true);
    UseEntityCallback.EVENT
        .invoker()
        .interact(player, context.getWorld(), Hand.MAIN_HAND, body, null);
  }

  private static void carrierLosesTheBody(
      final TestContext context, final Consumer<ServerPlayerEntity> how) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity body = body(context, rig);
    BodyCarrying.pickUp(player, body);
    how.accept(player);
    when(
        context,
        SOON,
        () -> !body.isCarried(),
        "The body should be let go",
        () -> {
          context.assertFalse(body.isRemoved(), "The body should be left behind");
          context.assertFalse(BodyCarrying.isCarrying(player), "The player should be free");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCarrierWhoChangesDimensionLeavesTheBody(final TestContext context) {
    final ServerWorld end = context.getWorld().getServer().getWorld(World.END);
    carrierLosesTheBody(
        context,
        player ->
            player.teleportTo(
                new TeleportTarget(
                    end, FAR_OUT_IN_THE_END, Vec3d.ZERO, 0.0f, 0.0f, TeleportTarget.NO_OP)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCarrierWhoDiesDropsTheBody(final TestContext context) {
    carrierLosesTheBody(context, ServerPlayerEntity::kill);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCarrierWhoLogsOutDropsTheBody(final TestContext context) {
    carrierLosesTheBody(
        context, player -> ConnectedTestPlayer.leaveWithoutFinishing(context, player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aReArmTakesTheBodyOffItsCarrier(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity body = body(context, rig);
    BodyCarrying.pickUp(player, body);
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> site.withShift(site.shift().nextArming()));
    when(
        context,
        SOON,
        body::isRemoved,
        "The body should go when the vault re-arms",
        () -> {
          context.assertFalse(BodyCarrying.isCarrying(player), "The player should be free");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBodyThatUnloadsFreesItsCarrier(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity body = body(context, rig);
    BodyCarrying.pickUp(player, body);
    body.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK);
    when(
        context,
        SOON,
        () -> !BodyCarrying.isCarrying(player),
        "The player should be free once the body is gone",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyOnePlayerCarriesABody(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity first = player(context, LEFT);
    final ServerPlayerEntity second = player(context, RIGHT);
    final CountingOrderEntity body = body(context, rig);
    sneakAndUse(context, first, body);
    sneakAndUse(context, second, body);
    context.assertEquals(body.carrierId(), first.getId(), "the carrier of the body");
    context.assertFalse(BodyCarrying.isCarrying(second), "The second player should carry nothing");
    rig.finish(first, second);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aFullInventoryIsKeptWhileCarrying(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    IntStream.range(0, player.getInventory().size())
        .forEach(slot -> player.getInventory().setStack(slot, new ItemStack(Items.EMERALD, 64)));
    BodyCarrying.pickUp(player, body(context, rig));
    context.assertTrue(player.getOffHandStack().isEmpty(), "The off hand should be empty too");
    player.dropSelectedItem(true);
    BodyCarrying.putDown(player);
    context.assertEquals(
        player.getInventory().count(Items.EMERALD),
        player.getInventory().size() * 64,
        "emeralds after carrying a body");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCarrierCannotRide(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    BodyCarrying.pickUp(player, body(context, rig));
    context.assertFalse(
        player.startRiding(context.spawnEntity(EntityType.MINECART, LEFT)),
        "A carrier should stay on foot");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCarriedBodyIsFoundEvenInAHidingPlace(final TestContext context) {
    final VaultTestRig rig = rig(context);
    List.of(Direction.WEST, Direction.NORTH, Direction.SOUTH, Direction.DOWN)
        .forEach(side -> context.setBlockState(MIDDLE.offset(side), Blocks.STONE));
    final ServerPlayerEntity player = player(context, MIDDLE);
    final CountingOrderEntity body = body(context, rig);
    final CountingOrderEntity watcher = stationed(context, rig, VaultEnemies.TURNKEY, RIGHT);
    watcher.setAiDisabled(true);
    watcher.setHeadYaw(FACING_THE_MIDDLE);
    BodyCarrying.pickUp(player, body);
    when(
        context,
        SOON,
        () -> body.body().found(),
        "A guard should see a carried body",
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSavedBodyLoadsAsTheSameBody(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final NbtCompound saved = body(context, rig).writeNbt(new NbtCompound());
    final CountingOrderEntity loaded = VaultEnemies.TURNKEY.create(context.getWorld());
    loaded.readNbt(saved);
    context.assertTrue(loaded.bodyState() == BodyState.DEAD, "He should still be dead");
    context.assertTrue(loaded.site().equals(Optional.of(rig.site())), "He should keep his vault");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void onlyTwoBlocksOfWaterHideABody(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity body = body(context, rig);
    context.setBlockState(MIDDLE, Blocks.WATER);
    context.assertFalse(hidden(context, body), "One block of water should not hide a body");
    context.setBlockState(MIDDLE.up(), Blocks.WATER);
    context.assertTrue(hidden(context, body), "Two blocks of water should hide a body");
    context.setBlockState(MIDDLE, Blocks.AIR);
    context.setBlockState(MIDDLE.up(), Blocks.AIR);
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBodyOnAPathInTheOpenIsNotHidden(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockState path = Blocks.DIRT_PATH.getDefaultState();
    context.setBlockState(MIDDLE.down(), path);
    Direction.Type.HORIZONTAL.forEach(
        side -> context.setBlockState(MIDDLE.down().offset(side), Blocks.STONE));
    final CountingOrderEntity body = body(context, rig);
    final Vec3d feet =
        context.getAbsolute(Vec3d.ofBottomCenter(MIDDLE)).subtract(0.0, 1.0 / 16, 0.0);
    body.setPosition(feet);
    context.assertFalse(hidden(context, body), "A body on open ground should not be hidden");
    rig.finish();
  }

  private static boolean hidden(final TestContext context, final CountingOrderEntity body) {
    return HidingPlace.hides(context.getWorld(), HidingPlace.cellOf(body));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSquadGuardLiesThereUntilHeWakes(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    guard.setAiDisabled(true);
    guard.callOut();
    Stuns.knockOut(guard, LONG_SLEEP);
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> site.withShift(site.shift().nextAlarm()));
    context.waitAndRun(
        SOON,
        () -> {
          context.assertFalse(guard.isRemoved(), "He should still be lying there");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSquadGuardWhoWakesAfterTheAlarmIsBackOnDuty(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    guard.setAiDisabled(true);
    guard.callOut();
    Stuns.knockOut(guard, SHORT_SLEEP);
    VaultSites.of(context.getWorld())
        .update(rig.site().key(), site -> site.withShift(site.shift().nextAlarm()));
    when(
        context,
        SHORT_SLEEP,
        guard::isLying,
        "A knocked out guard should lie down",
        () ->
            when(
                context,
                SOON,
                () -> !guard.isLying(),
                "He should wake",
                () ->
                    context.waitAndRun(
                        SOON,
                        () -> {
                          context.assertFalse(guard.isRemoved(), "He should be back on duty");
                          rig.finish();
                        })));
  }

  private static void isTaught(final TestContext context, final ItemStack held, final String key) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer reader =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT);
    final ServerPlayerEntity player = reader.player();
    final CountingOrderEntity body = body(context, rig);
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
    UseEntityCallback.EVENT
        .invoker()
        .interact(player, context.getWorld(), Hand.MAIN_HAND, body, null);
    player.setStackInHand(Hand.MAIN_HAND, held);
    when(
        context,
        SOON,
        () -> reader.receivedMessageKeys().containsAll(List.of("heistcraft.body.pick_up", key)),
        "The hint should name " + key,
        () -> rig.finish(player));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void thePickUpHintNamesTheInteractKeyWithAGunOut(final TestContext context) {
    isTaught(context, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL), GunKeyNames.INTERACT);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void thePickUpHintNamesTheUseKeyOtherwise(final TestContext context) {
    isTaught(context, new ItemStack(Items.DIAMOND_SWORD), GunKeyNames.USE);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardWhoWakesFreesHisCarrier(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity guard = stationed(context, rig, VaultEnemies.TURNKEY, MIDDLE);
    guard.setAiDisabled(true);
    Stuns.knockOut(guard, SHORT_SLEEP);
    when(
        context,
        SHORT_SLEEP,
        guard::isLying,
        "A knocked out guard should lie down",
        () -> {
          BodyCarrying.pickUp(player, guard);
          when(
              context,
              SOON,
              () -> !guard.isLying(),
              "He should wake",
              () -> {
                context.assertFalse(guard.isCarried(), "He should be on his own feet");
                context.assertFalse(BodyCarrying.isCarrying(player), "The player should be free");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBodyIsLiftedOutOfACart(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, LEFT);
    final CountingOrderEntity body = body(context, rig);
    body.startRiding(context.spawnEntity(EntityType.MINECART, MIDDLE), true);
    BodyCarrying.pickUp(player, body);
    context.assertFalse(body.hasVehicle(), "The body should leave the cart");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBodyGoesWhereThePlayerLooksUnlessThereIsNoRoom(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = player(context, MIDDLE);
    final CountingOrderEntity body = body(context, rig);
    final BlockPos beside = context.getAbsolutePos(MIDDLE.east(2));
    BodyCarrying.pickUp(player, body);
    player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, Vec3d.ofBottomCenter(beside));
    BodyCarrying.putDown(player);
    context.assertEquals(body.getBlockPos(), beside, "where a body is put down");
    BodyCarrying.pickUp(player, body);
    context.setBlockState(MIDDLE.east(), Blocks.STONE);
    context.setBlockState(MIDDLE.east().up(), Blocks.STONE);
    BodyCarrying.putDown(player);
    context.assertTrue(
        context.getWorld().isSpaceEmpty(body), "A body should never be put inside a block");
    rig.finish(player);
  }
}
