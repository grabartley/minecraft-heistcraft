package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.command.HeistCraftCommands;
import com.grahambartley.heistcraft.command.OperatorGate;
import com.grahambartley.heistcraft.command.SizeCommands;
import com.grahambartley.heistcraft.command.StatusCommand;
import com.grahambartley.heistcraft.config.ConfigFile;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigLoader;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.SizeBound;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class HeistCraftCommandsGameTest implements FabricGameTest {

  private static final String BATCH = "heistcraft-commands";
  private static final String TEMPLATE = "heistcraft:frame_pad";
  private static final int TICK_LIMIT = 40;

  private static final int OPERATOR = OperatorGate.OP_PERMISSION_LEVEL;
  private static final int ORDINARY_PLAYER = 0;

  private static final String STYLE = "glass_door";
  private static final Direction FACING = Direction.NORTH;

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAcceptedChangeSurvivesBeingReadBackFromTheWorldSave(TestContext context) {
    withDefaults(
        context,
        () -> {
          CommandRun.execute(context, OPERATOR, setBound(SizeBound.MAX_DOOR_HEIGHT, 3));

          context.assertTrue(
              storedConfig(context).multiBlock().maxDoorHeight() == 3,
              "The change should survive the round trip, got " + storedConfig(context));
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAcceptedChangeReachesAlreadyConnectedPlayers(TestContext context) {
    withDefaults(
        context,
        () -> {
          try (ConnectedTestPlayer player = ConnectedTestPlayer.join(context)) {
            player.forgetReceived();

            CommandRun.execute(context, OPERATOR, setBound(SizeBound.MAX_DOOR_WIDTH, 3));

            final List<HeistCraftConfig> received = player.receivedConfigs();
            context.assertTrue(
                received.size() == 1, "Exactly one config should have arrived, got " + received);
            context.assertTrue(
                received.getFirst().multiBlock().maxDoorWidth() == 3,
                "The connected player should have been sent the change, got " + received);
          }
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void statusIsReadableWithoutOperatorPermission(TestContext context) {
    withDefaults(
        context,
        () -> {
          final CommandRun run = CommandRun.execute(context, ORDINARY_PLAYER, status());

          context.assertTrue(run.succeeded(), "Anybody may read the status, got " + run);
          context.assertTrue(
              run.said(DoorTestSupport.english(StatusCommand.HEADER_KEY)),
              "Status should name itself, got " + run);
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void statusReportsTheBoundsThatAreActuallyInForce(TestContext context) {
    withDefaults(
        context,
        () -> {
          CommandRun.execute(context, OPERATOR, setBound(SizeBound.MAX_DOOR_HEIGHT, 3));

          final CommandRun run = CommandRun.execute(context, OPERATOR, status());

          context.assertTrue(
              run.said(expectedSizeLine(ServerConfigHolder.current().multiBlock())),
              "Status should report the bounds in force, got " + run);
        });
    context.complete();
  }

  private static String expectedSizeLine(final MultiBlockConfig multiBlock) {
    return Text.translatable(
            SizeCommands.STATUS_KEY,
            multiBlock.minDoorHeight(),
            multiBlock.maxDoorHeight(),
            multiBlock.minDoorWidth(),
            multiBlock.maxDoorWidth(),
            Boolean.toString(multiBlock.splitWideDoorsIntoDoubleDoors()))
        .getString();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLoweredMaximumAppliesToTheNextPlacementWithoutARestart(TestContext context) {
    withDefaults(
        context,
        () -> {
          CommandRun.execute(context, OPERATOR, setBound(SizeBound.MAX_DOOR_HEIGHT, 3));

          final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 4);
          final BlockPos absoluteOrigin = context.getAbsolutePos(origin);
          final ActionResult result = placeDoorAt(context, absoluteOrigin);

          context.assertTrue(result == ActionResult.SUCCESS, "The door should still place");
          final DoorStructure placed = structureAt(context, absoluteOrigin);
          context.assertTrue(
              placed.height() == 3,
              "The new maximum should bound the next placement, got " + placed.height());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRaisedMinimumRefusesAnOpeningThatWasFineBefore(TestContext context) {
    withDefaults(
        context,
        () -> {
          CommandRun.execute(context, OPERATOR, setBound(SizeBound.MIN_DOOR_HEIGHT, 3));

          final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 2);
          final ItemStack held = new ItemStack(door().asItem(), 2);
          final ActionResult result =
              DoorTestSupport.placeDoorItem(context, held, context.getAbsolutePos(origin), FACING);

          context.assertTrue(
              result == ActionResult.FAIL, "A doorway below the new minimum is refused");
          context.assertTrue(held.getCount() == 2, "A refusal should not consume the item");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void loweringTheMaximumLeavesDoorsAlreadyPlacedAlone(TestContext context) {
    withDefaults(
        context,
        () -> {
          final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, 4);
          final BlockPos absoluteOrigin = context.getAbsolutePos(origin);
          placeDoorAt(context, absoluteOrigin);
          final DoorStructure placed = structureAt(context, absoluteOrigin);

          CommandRun.execute(context, OPERATOR, setBound(SizeBound.MAX_DOOR_HEIGHT, 3));

          context.assertTrue(
              structureAt(context, absoluteOrigin).equals(placed),
              "An existing door keeps the shape it was built with");
          for (final BlockPos pos : placed.positions()) {
            context.assertTrue(
                context.getWorld().getBlockState(pos).getBlock() instanceof DoorBlock,
                "An existing door should still be whole, missing at " + pos);
          }
          context.assertTrue(
              DoorStructureToggle.setOpen(context.getWorld(), placed, true, null),
              "An existing door should still open after the bounds moved under it");
        });
    context.complete();
  }

  private static void withDefaults(final TestContext context, final Runnable body) {
    final ServerConfigService service = installedService();
    final HeistCraftConfig original = service.get();
    try {
      service.update(HeistCraftConfig.DEFAULT);
      body.run();
    } finally {
      service.update(original);
    }
  }

  private static ServerConfigService installedService() {
    return ServerConfigHolder.service()
        .orElseThrow(
            () -> new IllegalStateException("A started server should have a config service"));
  }

  private static HeistCraftConfig storedConfig(final TestContext context) {
    return ConfigFile.load(
        ServerConfigLoader.pathsFor(context.getWorld().getServer()), Instant.EPOCH);
  }

  private static BaseDoorBlock door() {
    return DoorTestSupport.multiBlockDoorNamed(STYLE);
  }

  private static ActionResult placeDoorAt(final TestContext context, final BlockPos absolutePos) {
    return DoorTestSupport.placeDoorItem(
        context, new ItemStack(door().asItem(), 1), absolutePos, FACING);
  }

  private static DoorStructure structureAt(final TestContext context, final BlockPos absolutePos) {
    final Optional<DoorStructure> placed = DoorStructures.at(context.getWorld(), absolutePos);
    return placed.orElseThrow(
        () -> new IllegalStateException("No door structure at " + absolutePos));
  }

  private static String setBound(final SizeBound bound, final int value) {
    return HeistCraftCommands.ROOT
        + " "
        + SizeCommands.NODE
        + " "
        + bound.optionName()
        + " "
        + value;
  }

  private static String status() {
    return HeistCraftCommands.ROOT + " " + StatusCommand.NODE;
  }

  private TestFunction test(final String name, final Consumer<TestContext> body) {
    return new TestFunction(BATCH, BATCH + "." + name, TEMPLATE, TICK_LIMIT, 0L, true, body);
  }

  @FunctionalInterface
  private interface PerBoundBody {
    void run(TestContext context, SizeBound bound);
  }
}
