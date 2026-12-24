package com.grahambartley.heistcraft.gametest.vault;

import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.FACING_AWAY;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.awareness;
import static com.grahambartley.heistcraft.gametest.vault.WatcherScene.guard;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.network.GlassCutPayload;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.glass.GlassCutRules;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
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
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class GlassCutterGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "glass-cutter";
  private static final int LIMIT = 100;
  private static final int HEARD_TICKS = 30;
  private static final int HALFWAY = GlassCutRules.GLASS_TICKS / 2;
  private static final BlockPos STAND = new BlockPos(4, 1, 2);
  private static final BlockPos GLASS = new BlockPos(4, 2, 3);
  private static final BlockPos SENSOR = new BlockPos(6, 1, 2);
  private static final Set<BlockPos> PROTECTED = ConcurrentHashMap.newKeySet();

  static {
    PlayerBlockBreakEvents.BEFORE.register(
        (world, player, pos, state, blockEntity) -> !PROTECTED.contains(pos));
  }

  private static ConnectedTestPlayer joined(final TestContext context) {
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
    final List<GlassCutPayload> shown = joined.receivedGlassCuts();
    context.assertEquals(shown.size(), 2, "messages about the cut");
    context.assertEquals(shown.getFirst().needed(), GlassCutRules.GLASS_TICKS, "ticks shown");
    context.assertEquals(
        shown.getFirst().pos(), context.getAbsolutePos(GLASS), "block the line is on");
    context.assertTrue(shown.getLast().over(), "The line should go when the cut is done");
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
