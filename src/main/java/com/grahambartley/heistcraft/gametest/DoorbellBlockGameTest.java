package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.knock.DoorbellBlock;
import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.sound.ModSounds;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

public final class DoorbellBlockGameTest implements FabricGameTest {

  private static final String BATCH = "doorbells";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 80;
  private static final BlockPos WALL = new BlockPos(2, 1, 1);
  private static final BlockPos BELL = WALL.south();
  private static final String CHIME = "heistcraft:" + ModSounds.CHIME_NAME;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pressingADoorbellChimesForAPlayerNearby(TestContext context) {
    hangBell(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, BELL.south(2));

    context.useBlock(BELL, presser(context));

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, listener, BELL).contains(CHIME),
        "A player nearby should hear the chime, got " + listener.receivedSounds());
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theButtonClickIsHeardThroughTheSamePlayerAsTheChime(TestContext context) {
    hangBell(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, BELL.south(2));

    context.useBlock(BELL, presser(context));

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, listener, BELL)
            .contains(SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON.getId().toString()),
        "The press click should reach nearby players too, got " + listener.receivedSounds());
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerBeyondTheDoorbellRadiusHearsNothing(TestContext context) {
    hangBell(context);
    final ConnectedTestPlayer far = KnockTestSupport.listener(context, BELL.south(10));

    KnockTestSupport.withKnocking(
        knocking -> knocking.withDoorbells(doorbells -> doorbells.withRadius(6)),
        () -> context.useBlock(BELL, presser(context)));

    context.assertFalse(
        KnockTestSupport.soundsHeardAt(context, far, BELL).contains(CHIME),
        "A player outside the doorbell radius should not hear it");
    far.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPressedDoorbellPowersNothingAroundIt(TestContext context) {
    hangBell(context);

    context.useBlock(BELL, presser(context));

    context.assertTrue(bell(context).get(ButtonBlock.POWERED), "The doorbell should be pressed");
    for (final Direction side : Direction.values()) {
      context.assertFalse(
          context.getWorld().isReceivingRedstonePower(context.getAbsolutePos(BELL.offset(side))),
          "A doorbell gives no redstone signal, yet the " + side + " side is powered");
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void pressingADoorbellNeverOpensTheDoorBesideIt(TestContext context) {
    hangBell(context);
    LockTestSupport.placeVanillaDoor(context, WALL.east());

    context.useBlock(BELL, presser(context));

    context.assertTrue(
        context.getWorld().getReceivedStrongRedstonePower(context.getAbsolutePos(WALL)) == 0,
        "The wall a doorbell hangs on should not be strongly powered, so it passes nothing on");
    context.assertFalse(
        DoorTestSupport.isOpen(context, WALL.east()),
        "Ringing the doorbell must not open the door beside it");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorRightBesideTheDoorbellStaysShut(TestContext context) {
    hangBell(context);
    LockTestSupport.placeVanillaDoor(context, BELL.east());

    context.useBlock(BELL, presser(context));

    context.assertTrue(bell(context).get(ButtonBlock.POWERED), "The doorbell should be pressed");
    context.assertFalse(
        DoorTestSupport.isOpen(context, BELL.east()),
        "Ringing the doorbell must not open a door that touches it");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRungDoorbellStaysDownUntilItCanRingAgain(TestContext context) {
    context.assertTrue(
        ServerConfigHolder.current().knocking().doorbells().cooldownTicks()
            == DoorbellConfig.DEFAULT_COOLDOWN_TICKS,
        "This test expects the shipped doorbell cooldown to be in force");
    hangBell(context);

    context.useBlock(BELL, presser(context));

    context.runAtTick(
        DoorbellBlock.PRESS_TICKS + 5,
        () ->
            context.assertTrue(
                bell(context).get(ButtonBlock.POWERED),
                "A doorbell still ringing should stay down past a button's press time"));
    context.runAtTick(
        DoorbellConfig.DEFAULT_COOLDOWN_TICKS + 5,
        () -> {
          context.assertFalse(
              bell(context).get(ButtonBlock.POWERED),
              "A doorbell should come back up once its cooldown ends");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSecondPressWhileDownDoesNotChimeAgain(TestContext context) {
    hangBell(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, BELL.south(2));
    final PlayerEntity presser = presser(context);

    context.useBlock(BELL, presser);
    context.useBlock(BELL, presser);

    final List<String> heard = KnockTestSupport.soundsHeardAt(context, listener, BELL);
    context.assertTrue(
        heard.stream().filter(CHIME::equals).count() == 1,
        "Pressing a doorbell that is still down should not chime twice, got " + heard);
    listener.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSilencedDoorbellStillPresses(TestContext context) {
    hangBell(context);
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, BELL.south(2));

    KnockTestSupport.withKnocking(
        knocking -> knocking.withDoorbells(doorbells -> doorbells.withEnabled(false)),
        () -> context.useBlock(BELL, presser(context)));

    context.assertFalse(
        KnockTestSupport.soundsHeardAt(context, listener, BELL).contains(CHIME),
        "A doorbell on a server that turned them off should not chime");
    context.assertTrue(
        bell(context).get(ButtonBlock.POWERED), "A silenced doorbell should still press");
    listener.close();
    context.runAtTick(
        DoorbellBlock.PRESS_TICKS + 2,
        () -> {
          context.assertFalse(
              bell(context).get(ButtonBlock.POWERED),
              "A silenced doorbell comes back up after a button's press time");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorbellPlacesOnAWallBesideTheDoor(TestContext context) {
    context.setBlockState(WALL, Blocks.STONE);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);

    context.useStackOnBlock(player, new ItemStack(Doorbells.item()), WALL, Direction.SOUTH);

    final BlockState placed = context.getBlockState(BELL);
    context.assertTrue(placed.isOf(Doorbells.block()), "The doorbell should have been placed");
    context.assertTrue(
        placed.get(ButtonBlock.FACE) == BlockFace.WALL, "It should hang on the wall");
    context.complete();
  }

  private static void hangBell(final TestContext context) {
    context.setBlockState(WALL, Blocks.STONE);
    context.setBlockState(
        BELL,
        Doorbells.block()
            .getDefaultState()
            .with(ButtonBlock.FACE, BlockFace.WALL)
            .with(ButtonBlock.FACING, Direction.SOUTH));
  }

  private static BlockState bell(final TestContext context) {
    return context.getBlockState(BELL);
  }

  private static PlayerEntity presser(final TestContext context) {
    return context.createMockPlayer(GameMode.SURVIVAL);
  }
}
