package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.FACING_AWAY;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.awareness;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.guard;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.glass.GlassCutRules;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.shared.animation.api.Clip;
import com.grahambartley.shared.animation.api.ClipChannel;
import com.grahambartley.shared.animation.api.ClipPlay;
import com.grahambartley.shared.animation.api.PlayerClips;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.border.WorldBorder;

public final class GlassCutterGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "glass-cutter";
  private static final int LIMIT = 100;
  private static final int HEARD_TICKS = 30;
  private static final int HALFWAY = GlassCutRules.GLASS_TICKS / 2;
  private static final BlockPos STAND = new BlockPos(4, 1, 2);
  private static final BlockPos GLASS = new BlockPos(4, 2, 3);
  private static final BlockPos SENSOR = new BlockPos(6, 1, 2);
  private static final BlockPos BESIDE = new BlockPos(2, 1, 2);
  private static final String BORDER_BATCH = "glass-cutter-border";
  private static final double BORDER_SIZE = 100.0;
  private static final int SEEN_WITHIN = 60;
  private static final Clip OTHER_MOVE =
      new Clip(Identifier.of("heistcraft_gametest", "other"), "move");
  private static final Set<BlockPos> PROTECTED = ConcurrentHashMap.newKeySet();

  static {
    PlayerBlockBreakEvents.BEFORE.register(
        (world, player, pos, state, blockEntity) -> !PROTECTED.contains(pos));
  }

  private static ConnectedTestPlayer joined(final TestContext context) {
    context.setBlockState(STAND.down(), Blocks.STONE);
    final ConnectedTestPlayer joined =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND);
    joined.player().getInventory().clear();
    joined.player().setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.glassCutter()));
    lookAt(context, joined.player(), GLASS);
    return joined;
  }

  private static ServerPlayerEntity cutter(final TestContext context, final Block target) {
    context.setBlockState(GLASS, target);
    return joined(context).player();
  }

  private static void lookAt(
      final TestContext context, final ServerPlayerEntity player, final BlockPos target) {
    player.lookAt(EntityAnchor.EYES, context.getAbsolutePos(target).toCenterPos());
  }

  private static ActionResult press(final TestContext context, final ServerPlayerEntity player) {
    final BlockPos pos = context.getAbsolutePos(GLASS);
    final Vec3d front = pos.toCenterPos().add(0.0, 0.0, -0.5);
    return player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(front, Direction.NORTH, pos, false));
  }

  private static void hold(final ServerPlayerEntity player, final int ticks) {
    for (int tick = 0; tick < ticks; tick++) {
      player.playerTick();
    }
  }

  private static void cutThrough(final TestContext context, final ServerPlayerEntity player) {
    press(context, player);
    hold(player, GlassCutRules.GLASS_TICKS);
  }

  private static ConnectedTestPlayer watcher(final TestContext context) {
    return ConnectedTestPlayer.join(context, "glass-watcher")
        .listeningTo(GlassCutPayload.ID)
        .inSurvival()
        .standingAt(context, BESIDE);
  }

  private static List<GlassCutPayload> cutsSeen(
      final ConnectedTestPlayer watcher, final ServerPlayerEntity cutter) {
    return watcher.receivedGlassCuts().stream()
        .filter(cut -> cut.cutter() == cutter.getId())
        .toList();
  }

  private static void whenSeen(
      final TestContext context,
      final ServerPlayerEntity player,
      final ConnectedTestPlayer watcher,
      final Runnable then) {
    TestWaits.when(
        context,
        SEEN_WITHIN,
        () -> {
          context.getWorld().getChunkManager().updatePosition(watcher.player());
          return PlayerLookup.tracking(player).contains(watcher.player());
        },
        "The watcher should come to see the player",
        then);
  }

  private static void assertEndsTheCut(
      final TestContext context, final Consumer<ServerPlayerEntity> interruption) {
    context.setBlockState(GLASS, Blocks.GLASS);
    final ConnectedTestPlayer joined = joined(context).listeningTo(GlassCutPayload.ID);
    final ServerPlayerEntity player = joined.player();
    press(context, player);
    hold(player, HALFWAY);
    interruption.accept(player);
    context.waitAndRun(
        2,
        () -> {
          context.assertTrue(
              cutsSeen(joined, player).getLast().over(), "The line should go with the cut");
          assertStands(context, Blocks.GLASS, "The glass should stay in");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  private static void assertStands(final TestContext context, final Block block, final String why) {
    context.assertTrue(context.getBlockState(GLASS).isOf(block), why);
  }

  private static void assertGone(final TestContext context) {
    context.assertTrue(context.getBlockState(GLASS).isAir(), "The glass should be out");
  }

  private static int carried(final ServerPlayerEntity player, final Item item) {
    return player.getInventory().count(item);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoSecondsTakesTheGlassAndOneUse(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    press(context, player);
    hold(player, GlassCutRules.GLASS_TICKS - 1);
    assertStands(context, Blocks.GLASS, "The glass should stay in until the cut is done");
    hold(player, 1);
    assertGone(context);
    context.assertEquals(carried(player, Items.GLASS), 1, "glass in the inventory");
    context.assertEquals(player.getMainHandStack().getDamage(), 1, "uses spent");
    context.assertFalse(player.isUsingItem(), "The cut should be over");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aColouredPaneComesOutAsThatPane(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.RED_STAINED_GLASS_PANE);
    cutThrough(context, player);
    assertGone(context);
    context.assertEquals(carried(player, Items.RED_STAINED_GLASS_PANE), 1, "panes carried");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void glassDropsWhenThereIsNoRoomForIt(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    for (int slot = 0; slot < player.getInventory().main.size(); slot++) {
      if (player.getInventory().main.get(slot).isEmpty()) {
        player.getInventory().main.set(slot, new ItemStack(Items.DIRT, 64));
      }
    }
    player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.SHIELD));
    cutThrough(context, player);
    assertGone(context);
    final List<ItemEntity> dropped =
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                Box.from(player.getPos()).expand(4.0),
                item -> item.getStack().isOf(Items.GLASS));
    context.assertEquals(dropped.size(), 1, "glass on the floor");
    dropped.forEach(ItemEntity::discard);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theLastUseBreaksTheCutter(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    player.getMainHandStack().setDamage(GlassCutRules.USES - 1);
    cutThrough(context, player);
    assertGone(context);
    context.assertEquals(carried(player, HeistGear.glassCutter()), 0, "cutters left");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lettingGoStartsTheCutAgain(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    press(context, player);
    hold(player, HALFWAY);
    player.stopUsingItem();
    press(context, player);
    hold(player, GlassCutRules.GLASS_TICKS - 1);
    assertStands(context, Blocks.GLASS, "The first half should not count");
    hold(player, 1);
    assertGone(context);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void lookingAwayEndsTheCut(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    press(context, player);
    hold(player, HALFWAY);
    lookAt(context, player, STAND);
    hold(player, 1);
    context.assertFalse(player.isUsingItem(), "Looking away should end the cut");
    lookAt(context, player, GLASS);
    hold(player, GlassCutRules.GLASS_TICKS);
    assertStands(context, Blocks.GLASS, "An ended cut should not carry on by itself");
    context.assertEquals(player.getMainHandStack().getDamage(), 0, "uses spent");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theCutterRefusesWhatIsNotLooseGlass(final TestContext context) {
    final List<Block> refused =
        List.of(
            VaultBlocks.shells().getFirst(), Blocks.IRON_TRAPDOOR, Blocks.IRON_DOOR, Blocks.STONE);
    final ServerPlayerEntity player = cutter(context, Blocks.STONE);
    for (final Block block : refused) {
      context.setBlockState(GLASS, block);
      cutThrough(context, player);
      context.assertFalse(player.isUsingItem(), "Nothing to cut in " + block);
      assertStands(context, block, "The cutter should leave " + block);
    }
    context.assertEquals(player.getMainHandStack().getDamage(), 0, "uses spent");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anAdventurerCannotCutGlass(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    player.changeGameMode(GameMode.ADVENTURE);
    cutThrough(context, player);
    assertStands(context, Blocks.GLASS, "Who may not break glass may not cut it");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aProtectedAreaKeepsItsGlass(final TestContext context) {
    final BlockPos pos = context.getAbsolutePos(GLASS);
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    PROTECTED.add(pos);
    cutThrough(context, player);
    PROTECTED.remove(pos);
    assertStands(context, Blocks.GLASS, "A refused break should refuse the cut");
    context.assertEquals(carried(player, Items.GLASS), 0, "glass carried");
    context.assertEquals(player.getMainHandStack().getDamage(), 0, "uses spent");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theCutIsShownFromStartToEnd(final TestContext context) {
    context.setBlockState(GLASS, Blocks.GLASS);
    final ConnectedTestPlayer joined = joined(context).listeningTo(GlassCutPayload.ID);
    final ServerPlayerEntity player = joined.player();
    cutThrough(context, player);
    final List<GlassCutPayload> shown = cutsSeen(joined, player);
    context.assertEquals(shown.size(), 2, "messages about the cut");
    context.assertEquals(shown.getFirst().needed(), GlassCutRules.GLASS_TICKS, "ticks shown");
    context.assertEquals(
        shown.getFirst().pos(), context.getAbsolutePos(GLASS), "block the line is on");
    context.assertTrue(shown.getLast().over(), "The line should go when the cut is done");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayerNearbyIsShownTheWholeCut(final TestContext context) {
    context.setBlockState(GLASS, Blocks.GLASS);
    final ServerPlayerEntity player = joined(context).player();
    final ConnectedTestPlayer watcher = watcher(context);
    whenSeen(
        context,
        player,
        watcher,
        () -> {
          cutThrough(context, player);
          final List<GlassCutPayload> shown = cutsSeen(watcher, player);
          context.assertEquals(shown.size(), 2, "messages the watcher got");
          context.assertEquals(shown.getFirst().ticks(), 0, "ticks already cut");
          context.assertTrue(shown.getLast().over(), "The watcher should be told it ended");
          watcher.close();
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayerWhoArrivesLateIsShownTheCutSoFar(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    press(context, player);
    hold(player, HALFWAY);
    final ConnectedTestPlayer watcher = watcher(context);
    whenSeen(
        context,
        player,
        watcher,
        () -> {
          final List<GlassCutPayload> shown = cutsSeen(watcher, player);
          context.assertEquals(shown.size(), 1, "messages the watcher got");
          context.assertEquals(shown.getFirst().ticks(), HALFWAY, "ticks already cut");
          context.assertEquals(shown.getFirst().needed(), GlassCutRules.GLASS_TICKS, "ticks shown");
          watcher.close();
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void changingItemEndsTheCut(final TestContext context) {
    assertEndsTheCut(
        context,
        player -> {
          player.getInventory().selectedSlot = 1;
          hold(player, 1);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void losingTheUseOfTheHandEndsTheCut(final TestContext context) {
    assertEndsTheCut(context, ServerPlayerEntity::clearActiveItem);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void dyingEndsTheCut(final TestContext context) {
    assertEndsTheCut(context, ServerPlayerEntity::kill);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void twoCuttersOnOneBlockGetOneBlock(final TestContext context) {
    final ServerPlayerEntity first = cutter(context, Blocks.GLASS);
    final ServerPlayerEntity second = joined(context).player();
    press(context, first);
    press(context, second);
    for (int tick = 0; tick < GlassCutRules.GLASS_TICKS; tick++) {
      hold(first, 1);
      hold(second, 1);
    }
    assertGone(context);
    context.assertEquals(
        carried(first, Items.GLASS) + carried(second, Items.GLASS), 1, "glass between them");
    context.assertEquals(
        first.getMainHandStack().getDamage() + second.getMainHandStack().getDamage(),
        1,
        "uses spent between them");
    context.assertFalse(second.isUsingItem(), "The slower cut should be over");
    ConnectedTestPlayer.leaveWithoutFinishing(context, second);
    ConnectedTestPlayer.finish(context, first);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCaseOpenedBySomeoneElseEndsTheCut(final TestContext context) {
    final ServerPlayerEntity first = cutter(context, TestGlassCase.BLOCK);
    final ServerPlayerEntity second = joined(context).player();
    press(context, first);
    hold(first, HALFWAY);
    press(context, second);
    hold(second, 1);
    context.assertTrue(second.isUsingItem(), "The second cut should have started");
    hold(first, TestGlassCase.TICKS - HALFWAY);
    context.assertTrue(
        context.getBlockState(GLASS).get(TestGlassCase.OPEN), "The case should be open");
    hold(second, 1);
    context.assertFalse(second.isUsingItem(), "There is nothing left to cut");
    context.assertEquals(second.getMainHandStack().getDamage(), 0, "uses the second cut spent");
    ConnectedTestPlayer.leaveWithoutFinishing(context, second);
    ConnectedTestPlayer.finish(context, first);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCutStartsOnGlassThePlayerHasJustTurnedTo(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    final float yaw = player.getYaw();
    final float pitch = player.getPitch();
    lookAt(context, player, BESIDE);
    hold(player, 2);
    player.setYaw(yaw);
    player.setPitch(pitch);
    press(context, player);
    hold(player, 1);
    context.assertTrue(player.isUsingItem(), "The cut should follow where the player looks now");
    hold(player, GlassCutRules.GLASS_TICKS - 1);
    assertGone(context);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void endingACutLeavesAnotherMovePlaying(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    press(context, player);
    hold(player, HALFWAY);
    PlayerClips.start(player, ClipPlay.held(OTHER_MOVE, ClipChannel.ACTION));
    player.stopUsingItem();
    context.assertTrue(
        PlayerClips.playing(player, ClipChannel.ACTION)
            .filter(play -> play.clip().equals(OTHER_MOVE))
            .isPresent(),
        "Only the cut's own move should stop with it");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBlockThatSaysHowItIsCutOpensInItsOwnTime(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, TestGlassCase.BLOCK);
    press(context, player);
    hold(player, TestGlassCase.TICKS - 1);
    context.assertFalse(
        context.getBlockState(GLASS).get(TestGlassCase.OPEN), "The case should still be shut");
    hold(player, 1);
    context.assertTrue(
        context.getBlockState(GLASS).get(TestGlassCase.OPEN), "The case should be open");
    context.assertEquals(player.getMainHandStack().getDamage(), 1, "uses spent");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aProtectedAreaKeepsItsCasesShut(final TestContext context) {
    final BlockPos pos = context.getAbsolutePos(GLASS);
    final ServerPlayerEntity player = cutter(context, TestGlassCase.BLOCK);
    PROTECTED.add(pos);
    press(context, player);
    hold(player, TestGlassCase.TICKS);
    PROTECTED.remove(pos);
    context.assertFalse(
        context.getBlockState(GLASS).get(TestGlassCase.OPEN), "The case should stay shut");
    context.assertEquals(player.getMainHandStack().getDamage(), 0, "uses spent");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BORDER_BATCH, tickLimit = LIMIT)
  public void groundThePlayerMayNotChangeKeepsItsGlass(final TestContext context) {
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    press(context, player);
    hold(player, GlassCutRules.GLASS_TICKS - 1);
    final WorldBorder border = context.getWorld().getWorldBorder();
    final WorldBorder.Properties before = border.write();
    final BlockPos pos = context.getAbsolutePos(GLASS);
    border.setCenter(pos.getX(), pos.getZ() - BORDER_SIZE / 2.0);
    border.setSize(BORDER_SIZE);
    hold(player, 1);
    final boolean started = press(context, player).isAccepted();
    border.load(before);
    assertStands(context, Blocks.GLASS, "Glass the player may not break should stay");
    context.assertFalse(started, "A cut should not start on it either");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void sculkHearsNothingOfACut(final TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    context.waitAndRun(
        2,
        () -> {
          cutThrough(context, player);
          assertGone(context);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertEquals(rig.site().run().heat(), 0, "heat from the cut");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardThreeBlocksAwayWhoCannotSeeDoesNotReact(final TestContext context) {
    final VaultTestRig rig = WatcherScene.rig(context).withBarracks(STAND);
    final ServerPlayerEntity player = cutter(context, Blocks.GLASS);
    final CountingOrderEntity guard = guard(context, rig, VaultEnemies.TURNKEY, FACING_AWAY);
    cutThrough(context, player);
    assertGone(context);
    context.waitAndRun(
        HEARD_TICKS,
        () -> {
          context.assertTrue(awareness(guard, player) == 0.0, "The guard should not notice");
          context.assertTrue(
              VaultNoise.last(context.getWorld(), rig.site()).isEmpty(),
              "The cut should leave no noise to walk to");
          context.assertEquals(rig.site().run().heat(), 0, "heat from the cut");
          rig.finish(player);
        });
  }
}
