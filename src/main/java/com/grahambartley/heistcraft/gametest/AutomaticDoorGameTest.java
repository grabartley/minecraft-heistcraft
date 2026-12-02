package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public final class AutomaticDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = PartingTestSupport.TEMPLATE;
  private static final String BATCH = "automatic-doors";
  private static final String BY_HAND_BATCH = "automatic-doors-by-hand";
  private static final int TICK_LIMIT = 160;
  private static final String STYLE = PartingTestSupport.AUTOMATIC;
  private static final BlockPos IN_RANGE = DoorTestSupport.WALL_CENTRE.north(2);
  private static final BlockPos OUT_OF_RANGE = new BlockPos(8, 1, 1);
  private static final int SEEN_BY = 15;
  private static final int CLOSED_BY = 45;

  private static DoorStructure place(final TestContext context) {
    return PartingTestSupport.place(context, STYLE, 1, 2);
  }

  private static ServerPlayerEntity playerAt(final TestContext context, final BlockPos relative) {
    return ConnectedTestPlayer.join(context).standingAt(context, relative).inSurvival().player();
  }

  private static void moveTo(
      final TestContext context, final ServerPlayerEntity player, final BlockPos relative) {
    final BlockPos absolute = context.getAbsolutePos(relative);
    player.refreshPositionAndAngles(
        absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 0.5, 0.0f, 0.0f);
  }

  private static void updateSliding(final UnaryOperator<SlidingDoorConfig> change) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(() -> new IllegalStateException("A started server has a config service"));
    service.update(service.get().withSlidingDoors(change.apply(service.get().slidingDoors())));
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itOpensForAPlayerInRange(final TestContext context) {
    final DoorStructure door = place(context);
    final ServerPlayerEntity player = playerAt(context, IN_RANGE);

    context.runAtTick(
        SEEN_BY,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true),
              "A player walking up should open the door, but it covers "
                  + PartingTestSupport.coversOf(context, door));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itStaysShutForAZombie(final TestContext context) {
    final DoorStructure door = place(context);
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, IN_RANGE);
    zombie.setAiDisabled(true);

    context.runAtTick(
        SEEN_BY + 10,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, false),
              "Only players open an automatic door");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itStaysShutWhenLocked(final TestContext context) {
    final DoorStructure door = place(context);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);
    final ServerPlayerEntity player = playerAt(context, IN_RANGE);

    context.runAtTick(
        SEEN_BY + 10,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, false),
              "A locked automatic door should stay shut for a player in range");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itClosesASecondAfterThePlayerLeaves(final TestContext context) {
    final DoorStructure door = place(context);
    final ServerPlayerEntity player = playerAt(context, IN_RANGE);

    context.runAtTick(SEEN_BY, () -> moveTo(context, player, OUT_OF_RANGE));
    context.runAtTick(
        SEEN_BY + 10,
        () ->
            context.assertTrue(
                DoorTestSupport.isOpenAt(context, door.origin()),
                "The door should wait a second before closing"));
    context.runAtTick(
        SEEN_BY + CLOSED_BY,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, false),
              "The door should close once nobody has been in range for a second, but covers "
                  + PartingTestSupport.coversOf(context, door));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void itGoesBackOpenWhenClosingOntoSomeone(final TestContext context) {
    final DoorStructure door = place(context);
    final ServerPlayerEntity player = playerAt(context, IN_RANGE);

    context.runAtTick(
        SEEN_BY,
        () -> {
          final ZombieEntity zombie =
              context.spawnEntity(
                  EntityType.ZOMBIE, DoorTestSupport.relative(context, door.origin()));
          zombie.setAiDisabled(true);
          moveTo(context, player, OUT_OF_RANGE);
        });
    context.runAtTick(
        SEEN_BY + CLOSED_BY,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true),
              "Closing onto someone in the doorway, the door should part again, but covers "
                  + PartingTestSupport.coversOf(context, door));
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void redstoneHoldsItOpenWithNobodyNear(final TestContext context) {
    final DoorStructure door = place(context);
    context.setBlockState(
        DoorTestSupport.relative(context, door.origin()).south(), Blocks.REDSTONE_BLOCK);

    context.runAtTick(
        CLOSED_BY,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true),
              "Redstone should hold the door open, but it covers "
                  + PartingTestSupport.coversOf(context, door));
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHandDoesNothingWhileItOpensOnApproach(final TestContext context) {
    final DoorStructure door = place(context);

    final ActionResult result = PartingTestSupport.interact(context, STYLE, door.origin());

    context.assertTrue(result == ActionResult.PASS, "a hand should be passed on");
    context.runAtTick(
        10,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, false), "a hand should not open it");
          context.complete();
        });
  }

  @BeforeBatch(batchId = BY_HAND_BATCH)
  public void turnAutomaticOpeningOff(final ServerWorld world) {
    updateSliding(sliding -> sliding.withAutomatic(sliding.automatic().withEnabled(false)));
  }

  @AfterBatch(batchId = BY_HAND_BATCH)
  public void turnAutomaticOpeningOn(final ServerWorld world) {
    updateSliding(sliding -> sliding.withAutomatic(sliding.automatic().withEnabled(true)));
  }

  @GameTest(templateName = TEMPLATE, batchId = BY_HAND_BATCH, tickLimit = TICK_LIMIT)
  public void withAutomaticOpeningOffItOpensByHandAndNotOnApproach(final TestContext context) {
    final DoorStructure door = place(context);
    final ServerPlayerEntity player = playerAt(context, IN_RANGE);

    context.runAtTick(
        SEEN_BY,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, false),
              "With automatic opening off, walking up should not open the door");
          context.assertTrue(
              PartingTestSupport.interact(context, STYLE, door.origin()) == ActionResult.SUCCESS,
              "With automatic opening off, a hand should open the door");
        });
    context.runAtTick(
        SEEN_BY + 10,
        () -> {
          context.assertTrue(
              PartingTestSupport.isSettled(context, door, true), "the door should be open");
          ConnectedTestPlayer.finish(context, player);
        });
  }
}
