package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.command.MoreDoorsCommands;
import com.grahambartley.moredoors.command.OperatorGate;
import com.grahambartley.moredoors.command.SizeCommands;
import com.grahambartley.moredoors.command.StatusCommand;
import com.grahambartley.moredoors.config.BoundsViolation;
import com.grahambartley.moredoors.config.ConfigFile;
import com.grahambartley.moredoors.config.DoorBounds;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigLoader;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.config.SizeBound;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class MoreDoorsCommandsGameTest implements FabricGameTest {

  private static final String BATCH = "more-doors-commands";
  private static final String TEMPLATE = "more-doors:frame_pad";
  private static final int TICK_LIMIT = 40;

  private static final int OPERATOR = OperatorGate.OP_PERMISSION_LEVEL;
  private static final int ORDINARY_PLAYER = 0;

  private static final String STYLE = "glass_door";
  private static final Direction FACING = Direction.NORTH;

  @CustomTestProvider
  public Collection<TestFunction> anOperatorCanSetEveryBound() {
    return perBound("operatorsets", MoreDoorsCommandsGameTest::assertOperatorCanSet);
  }

  @CustomTestProvider
  public Collection<TestFunction> aNonOperatorCanSetNoBound() {
    return perBound("nonoperatorrefused", MoreDoorsCommandsGameTest::assertNonOperatorIsRefused);
  }

  private static void assertOperatorCanSet(final TestContext context, final SizeBound bound) {
    final int value = bound.lowest() + 1;
    withDefaults(
        context,
        () -> {
          final CommandRun run = CommandRun.execute(context, OPERATOR, setBound(bound, value));

          context.assertTrue(run.succeeded(), "An operator should be obeyed, got " + run);
          context.assertTrue(
              bound.readFrom(currentBounds()) == value,
              bound + " should now read " + value + ", got " + currentBounds());
        });
    context.complete();
  }

  private static void assertNonOperatorIsRefused(final TestContext context, final SizeBound bound) {
    final int value = bound.lowest() + 1;
    withDefaults(
        context,
        () -> {
          final CommandRun run =
              CommandRun.execute(context, ORDINARY_PLAYER, setBound(bound, value));

          context.assertTrue(
              run.refusedBySyntax(), "A non-operator should not even see the node, got " + run);
          context.assertTrue(
              currentBounds().equals(MultiBlockConfig.DEFAULT.bounds()),
              "A refused command must change nothing, got " + currentBounds());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aNonOperatorCannotStopWideDoorsSplitting(TestContext context) {
    withDefaults(
        context,
        () -> {
          final CommandRun run = CommandRun.execute(context, ORDINARY_PLAYER, setSplitting(false));

          context.assertTrue(
              run.refusedBySyntax(), "A non-operator should not even see the node, got " + run);
          context.assertTrue(
              ServerConfigHolder.current().multiBlock().splitWideDoorsIntoDoubleDoors(),
              "A refused command must change nothing");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOperatorCanStopWideDoorsSplitting(TestContext context) {
    withDefaults(
        context,
        () -> {
          final CommandRun run = CommandRun.execute(context, OPERATOR, setSplitting(false));

          context.assertTrue(run.succeeded(), "An operator should be obeyed, got " + run);
          context.assertTrue(
              !ServerConfigHolder.current().multiBlock().splitWideDoorsIntoDoubleDoors(),
              "Splitting should now be off");
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aHeightMinimumAboveItsMaximumIsRejectedRatherThanClamped(TestContext context) {
    assertRejects(
        context,
        setBound(SizeBound.MIN_DOOR_HEIGHT, MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT + 1),
        BoundsViolation.MIN_HEIGHT_ABOVE_MAX_HEIGHT);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWidthMinimumAboveItsMaximumIsRejectedRatherThanClamped(TestContext context) {
    assertRejects(
        context,
        setBound(SizeBound.MIN_DOOR_WIDTH, MultiBlockConfig.DEFAULT_MAX_DOOR_WIDTH + 1),
        BoundsViolation.MIN_WIDTH_ABOVE_MAX_WIDTH);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aMaximumBelowItsMinimumIsRejectedRatherThanDraggingTheMinimumDown(
      TestContext context) {
    withDefaults(
        context,
        () -> {
          CommandRun.execute(context, OPERATOR, setBound(SizeBound.MIN_DOOR_HEIGHT, 4));

          final CommandRun run =
              CommandRun.execute(context, OPERATOR, setBound(SizeBound.MAX_DOOR_HEIGHT, 3));

          context.assertTrue(!run.succeeded(), "The pair is incoherent and must be refused");
          context.assertTrue(
              run.said(
                  DoorTestSupport.english(
                      BoundsViolation.MIN_HEIGHT_ABOVE_MAX_HEIGHT.translationKey())),
              "The refusal should say which rule was broken, got " + run);
          context.assertTrue(
              currentBounds().minHeight() == 4 && currentBounds().maxHeight() == 5,
              "A rejected pair must leave both bounds as they were, got " + currentBounds());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBelowFloorValueIsRefusedByTheArgumentItself(TestContext context) {
    withDefaults(
        context,
        () -> {
          final CommandRun run =
              CommandRun.execute(
                  context,
                  OPERATOR,
                  setBound(SizeBound.MIN_DOOR_HEIGHT, DoorBounds.LOWEST_HEIGHT - 1));

          context.assertTrue(
              run.refusedBySyntax(), "A height below the floor should be refused, got " + run);
          context.assertTrue(
              currentBounds().equals(MultiBlockConfig.DEFAULT.bounds()),
              "A refused command must change nothing, got " + currentBounds());
        });
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRejectedChangeNeverReachesTheWorldSave(TestContext context) {
    withDefaults(
        context,
        () -> {
          CommandRun.execute(
              context,
              OPERATOR,
              setBound(SizeBound.MIN_DOOR_WIDTH, MultiBlockConfig.DEFAULT_MAX_DOOR_WIDTH + 1));

          context.assertTrue(
              storedConfig(context).equals(MoreDoorsConfig.DEFAULT),
              "The world save should still hold what it held before, got " + storedConfig(context));
        });
    context.complete();
  }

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

            final List<MoreDoorsConfig> received = player.receivedConfigs();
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
  public void aRejectedChangeIsNotAnnouncedToAnybody(TestContext context) {
    withDefaults(
        context,
        () -> {
          try (ConnectedTestPlayer player = ConnectedTestPlayer.join(context)) {
            player.forgetReceived();

            CommandRun.execute(
                context,
                OPERATOR,
                setBound(SizeBound.MIN_DOOR_HEIGHT, MultiBlockConfig.DEFAULT_MAX_DOOR_HEIGHT + 1));

            context.assertTrue(
                player.receivedConfigs().isEmpty(),
                "Nothing changed, so nothing should have been sent, got "
                    + player.receivedConfigs());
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

  private static void assertRejects(
      final TestContext context, final String command, final BoundsViolation expected) {
    withDefaults(
        context,
        () -> {
          final CommandRun run = CommandRun.execute(context, OPERATOR, command);

          context.assertTrue(!run.succeeded(), "An incoherent pair must be refused, got " + run);
          context.assertTrue(
              run.said(DoorTestSupport.english(expected.translationKey())),
              "The refusal should say which rule was broken, got " + run);
          context.assertTrue(
              currentBounds().equals(MultiBlockConfig.DEFAULT.bounds()),
              "A rejected change must leave the bounds alone, got " + currentBounds());
        });
    context.complete();
  }

  private static void withDefaults(final TestContext context, final Runnable body) {
    final ServerConfigService service = installedService();
    final MoreDoorsConfig original = service.get();
    try {
      service.update(MoreDoorsConfig.DEFAULT);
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

  private static MoreDoorsConfig storedConfig(final TestContext context) {
    return ConfigFile.load(
        ServerConfigLoader.pathsFor(context.getWorld().getServer()), Instant.EPOCH);
  }

  private static DoorBounds currentBounds() {
    return ServerConfigHolder.current().multiBlock().bounds();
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
    return MoreDoorsCommands.ROOT
        + " "
        + SizeCommands.NODE
        + " "
        + bound.optionName()
        + " "
        + value;
  }

  private static String setSplitting(final boolean splitting) {
    return MoreDoorsCommands.ROOT
        + " "
        + SizeCommands.NODE
        + " "
        + "splitWideDoorsIntoDoubleDoors"
        + " "
        + splitting;
  }

  private static String status() {
    return MoreDoorsCommands.ROOT + " " + StatusCommand.NODE;
  }

  private Collection<TestFunction> perBound(final String name, final PerBoundBody body) {
    final List<TestFunction> tests = new ArrayList<>();
    for (final SizeBound bound : SizeBound.values()) {
      tests.add(
          test(
              name + "." + bound.optionName().toLowerCase(Locale.ROOT),
              context -> body.run(context, bound)));
    }
    return tests;
  }

  private TestFunction test(final String name, final Consumer<TestContext> body) {
    return new TestFunction(BATCH, BATCH + "." + name, TEMPLATE, TICK_LIMIT, 0L, true, body);
  }

  @FunctionalInterface
  private interface PerBoundBody {
    void run(TestContext context, SizeBound bound);
  }
}
