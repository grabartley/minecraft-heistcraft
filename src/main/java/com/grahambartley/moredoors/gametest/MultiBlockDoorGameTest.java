package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.attachment.DoorAttachmentStore;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.DoorSegment;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.structure.DoorLeafSplit;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureLink;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.explosion.AdvancedExplosionBehavior;

public final class MultiBlockDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = "more-doors:frame_pad";
  private static final String BATCH = "multi-block-doors";
  private static final int TICK_LIMIT = 40;
  private static final Direction FACING = Direction.NORTH;
  private static final String STYLE = "glass_door";
  private static final int REDSTONE_CYCLE_TICK_LIMIT = 80;
  private static final List<Integer> STRUCTURAL_HEIGHTS = List.of(2, 3);

  @CustomTestProvider
  public Collection<TestFunction> placesAtEverySupportedSize() {
    final List<TestFunction> tests = new ArrayList<>();
    final MultiBlockConfig limits = MultiBlockConfig.DEFAULT;
    for (int width = limits.minDoorWidth(); width <= limits.maxDoorWidth(); width++) {
      for (int height = limits.minDoorHeight(); height <= limits.maxDoorHeight(); height++) {
        final int placedWidth = width;
        final int placedHeight = height;
        tests.add(
            test(
                "placesatsize." + width + "x" + height,
                context -> assertPlacesWholly(context, placedWidth, placedHeight)));
      }
    }
    return tests;
  }

  @CustomTestProvider
  public Collection<TestFunction> splitsEveryWidthAsDocumented() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = 1; width <= MultiBlockConfig.DEFAULT.maxDoorWidth(); width++) {
      final int placedWidth = width;
      tests.add(
          test(
              "splitsatwidth." + width, context -> assertSplitsAsDocumented(context, placedWidth)));
    }
    return tests;
  }

  @CustomTestProvider
  public Collection<TestFunction> opensFromEveryPart() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final String corner : List.of("bottomleft", "topright", "middle")) {
      final String where = corner;
      tests.add(test("opensfrom." + where, context -> assertOpensFrom(context, where)));
    }
    return tests;
  }

  @CustomTestProvider
  public Collection<TestFunction> everySizeSurvivesARedstoneCycle() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int width = 1; width <= MultiBlockConfig.DEFAULT.maxDoorWidth(); width++) {
      for (final int height : STRUCTURAL_HEIGHTS) {
        final int cycledWidth = width;
        final int cycledHeight = height;
        tests.add(
            test(
                "redstonecycle." + width + "x" + height,
                REDSTONE_CYCLE_TICK_LIMIT,
                context -> assertSurvivesARedstoneCycle(context, cycledWidth, cycledHeight)));
      }
    }
    return tests;
  }

  private static void assertSurvivesARedstoneCycle(
      final TestContext context, final int width, final int height) {
    final DoorStructure door = place(context, width, height, true);
    final ServerWorld world = context.getWorld();
    final BlockPos lever = door.posAt(width - 1, 0).offset(FACING.getOpposite());
    world.setBlockState(lever, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

    context.runAtTick(
        context.getTick() + 10,
        () -> {
          for (final BlockPos pos : door.openPositions()) {
            context.assertTrue(
                world.getBlockState(pos).getBlock() instanceof DoorBlock
                    && world.getBlockState(pos).get(DoorBlock.OPEN),
                width + "x" + height + " should have swung whole, missing at " + pos);
          }
          world.setBlockState(lever, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        });
    context.runAtTick(
        context.getTick() + 30,
        () -> {
          for (final BlockPos pos : door.positions()) {
            context.assertTrue(
                world.getBlockState(pos).getBlock() instanceof DoorBlock
                    && !world.getBlockState(pos).get(DoorBlock.OPEN),
                width + "x" + height + " should have come back whole, missing at " + pos);
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakPlacingForcesASingleLeaf(TestContext context) {
    final DoorStructure door = place(context, 4, 3, false);

    context.assertTrue(!door.isDouble(), "Sneak placing should refuse to split the door");
    context.assertTrue(
        door.hingeForColumn(0) == door.hingeForColumn(3),
        "A single leaf should hinge every column the same way");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anObstructedOpeningLeavesNoPartialDoor(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 3, 3);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 3, 3);
    context.setBlockState(origin.offset(opening.widthDirection(), 1).up(1), Blocks.STONE);

    final Optional<DoorStructure> placed =
        DoorStructurePlacer.place(context.getWorld(), blockNamed(STYLE), opening, true);

    context.assertTrue(placed.isEmpty(), "An obstructed opening should refuse placement");
    context.assertTrue(
        DoorStructurePlacer.refusalFor(context.getWorld(), opening, true).orElseThrow()
            == RefusalReason.DOORWAY_OBSTRUCTED,
        "A blocked doorway should say so rather than claiming the opening is too small");
    for (final BlockPos pos : opening.positions()) {
      context.assertTrue(
          !(context.getWorld().getBlockState(pos).getBlock() instanceof DoorBlock),
          "A refused placement should leave no door block at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aVillagerOpeningOneCellSwingsTheWholeDoor(TestContext context) {
    final DoorStructure door = place(context, 3, 3, true);
    final ServerWorld world = context.getWorld();
    final BlockPos cell = door.posAt(1, 1);
    final DoorBlock block = (DoorBlock) world.getBlockState(cell).getBlock();

    block.setOpen(null, world, world.getBlockState(cell), cell, true);

    context.assertTrue(
        DoorStructureToggle.isOpen(world, door), "the whole structure should have opened");
    for (final BlockPos pos : door.swingOnlyPositions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock,
          "the leaf should have swung into " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aWindBurstOverSeveralCellsOpensTheDoorOnce(TestContext context) {
    final DoorStructure door = place(context, 3, 2, false);
    final ServerWorld world = context.getWorld();
    final Vec3d middle = Vec3d.ofCenter(door.posAt(1, 0));

    world.createExplosion(
        null,
        null,
        new AdvancedExplosionBehavior(true, false, Optional.of(1.22f), Optional.empty()),
        middle.x,
        middle.y,
        middle.z,
        2.5f,
        false,
        World.ExplosionSourceType.TRIGGER,
        ParticleTypes.GUST_EMITTER_SMALL,
        ParticleTypes.GUST_EMITTER_LARGE,
        SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST);

    context.assertTrue(
        DoorStructureToggle.isOpen(world, door), "one burst should leave the door open");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyPartChangesInTheSameTick(TestContext context) {
    final DoorStructure door = place(context, 4, 3, true);
    final ServerWorld world = context.getWorld();

    DoorStructureToggle.setOpen(world, door, true, null);

    for (final BlockPos pos : door.openPositions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock
              && world.getBlockState(pos).get(DoorBlock.OPEN),
          "The whole leaf should have swung, missing at " + pos);
    }
    for (final BlockPos pos : door.swingOnlyPositions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock,
          "The leaf should occupy the space it swung into: " + pos);
    }
    final Set<BlockPos> stillHeld = Set.copyOf(door.openPositions());
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          stillHeld.contains(pos) || world.getBlockState(pos).isAir(),
          "The leaf should have left the doorway behind it: " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoInteractionsInTheSameTickLeaveOneConsistentState(TestContext context) {
    final DoorStructure door = place(context, 3, 3, true);
    final ServerWorld world = context.getWorld();

    interactAt(context, door.posAt(0, 0));
    interactAt(context, door.openPosAt(2, 2));

    final boolean open = world.getBlockState(door.origin()).get(DoorBlock.OPEN);
    context.assertTrue(!open, "A second interaction on the swung leaf should bring it back");
    for (final BlockPos pos : door.positionsWhen(open)) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock
              && world.getBlockState(pos).get(DoorBlock.OPEN) == open,
          "Simultaneous interaction should leave one consistent state at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAnyPartRemovesTheWholeDoorAndDropsExactlyOne(TestContext context) {
    final DoorStructure door = place(context, 4, 3, true);
    final ServerWorld world = context.getWorld();
    final PlayerEntity breaker = context.createMockPlayer(GameMode.SURVIVAL);

    world
        .getBlockState(door.posAt(2, 1))
        .getBlock()
        .onBreak(world, door.posAt(2, 1), world.getBlockState(door.posAt(2, 1)), breaker);

    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          !(world.getBlockState(pos).getBlock() instanceof DoorBlock),
          "Breaking one part should remove the whole door, still standing at " + pos);
    }
    context.assertTrue(
        DoorStructures.at(world, door.origin()).isEmpty(),
        "The structure record should go with the door");
    context.runAtTick(
        context.getTick() + 5,
        () -> {
          context.assertTrue(
              countDropped(context, door, blockNamed(STYLE)) == 1, "Exactly one door should drop");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingInCreativeDropsNothing(TestContext context) {
    final DoorStructure door = place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    final PlayerEntity breaker = context.createMockPlayer(GameMode.CREATIVE);

    world
        .getBlockState(door.origin())
        .getBlock()
        .onBreak(world, door.origin(), world.getBlockState(door.origin()), breaker);

    context.runAtTick(
        context.getTick() + 5,
        () -> {
          context.assertTrue(
              countDropped(context, door, blockNamed(STYLE)) == 0,
              "Creative breaking drops nothing");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void poweringAnyPartOpensTheWholeDoorAndRemovingPowerClosesIt(TestContext context) {
    final DoorStructure door = place(context, 3, 3, true);
    final ServerWorld world = context.getWorld();
    final BlockPos lever = door.posAt(2, 0).offset(FACING.getOpposite());

    world.setBlockState(lever, Blocks.REDSTONE_BLOCK.getDefaultState());
    context.runAtTick(
        context.getTick() + 3,
        () -> {
          for (final BlockPos pos : door.openPositions()) {
            context.assertTrue(
                world.getBlockState(pos).getBlock() instanceof DoorBlock
                    && world.getBlockState(pos).get(DoorBlock.OPEN),
                "Power on any part should swing the whole leaf, missing at " + pos);
          }
          world.setBlockState(lever, Blocks.AIR.getDefaultState());
        });
    context.runAtTick(
        context.getTick() + 10,
        () -> {
          for (final BlockPos pos : door.positions()) {
            context.assertTrue(
                world.getBlockState(pos).getBlock() instanceof DoorBlock
                    && !world.getBlockState(pos).get(DoorBlock.OPEN),
                "Removing power should bring the leaf back, missing at " + pos);
          }
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theDoorItemFillsTheOpeningAndIsConsumedOnce(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 3, 3);
    final BlockPos absoluteOrigin = context.getAbsolutePos(origin);
    final ItemStack held = new ItemStack(blockNamed(STYLE).asItem(), 4);

    final ActionResult result = useItemAt(context, held, absoluteOrigin);

    context.assertTrue(result == ActionResult.SUCCESS, "Placing should claim the interaction");
    context.assertTrue(held.getCount() == 3, "Exactly one item should be consumed, got " + held);
    final Optional<DoorStructure> placed = DoorStructures.at(context.getWorld(), absoluteOrigin);
    context.assertTrue(placed.isPresent(), "The item should have built a structure");
    context.assertTrue(placed.orElseThrow().width() == 3, "The door should fill the opening");
    context.assertTrue(
        context.getWorld().getBlockState(absoluteOrigin).get(DoorBlock.FACING) == FACING,
        "The door should face the way a vanilla door placed the same way would");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpeningTooSmallRefusesWithoutConsumingTheItem(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 3, 1);
    final ItemStack held = new ItemStack(blockNamed(STYLE).asItem(), 2);

    final ActionResult result = useItemAt(context, held, context.getAbsolutePos(origin));

    context.assertTrue(result == ActionResult.FAIL, "A doorway too small should be refused");
    context.assertTrue(held.getCount() == 2, "A refusal should not consume the item");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aStructureSurvivesTheRoundTripThroughTheWorldSave(TestContext context) {
    final DoorStructure door = place(context, 4, 3, true);
    final ServerWorld world = context.getWorld();

    final NbtCompound written =
        DoorStructures.store(world).writeNbt(new NbtCompound(), world.getRegistryManager());
    final DoorAttachmentStore<DoorStructureLink> reloaded =
        DoorAttachmentStore.fromNbt(DoorStructures.TYPE, written, world.getRegistryManager());

    for (final BlockPos pos : door.positions()) {
      final Optional<DoorStructure> resolved = DoorStructures.resolve(reloaded, pos);
      context.assertTrue(resolved.isPresent(), "Every part should resolve after a reload: " + pos);
      context.assertTrue(
          resolved.orElseThrow().equals(door), "The reloaded structure should be unchanged");
    }
    context.complete();
  }

  @CustomTestProvider
  public Collection<TestFunction> losingItsFloorDropsTheWholeDoor() {
    final List<TestFunction> tests = new ArrayList<>();
    for (final int height : List.of(2, 4)) {
      final int placedHeight = height;
      tests.add(
          test(
              "losesfloor." + height,
              context -> assertLosingTheFloorRemovesIt(context, placedHeight)));
    }
    return tests;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorNeedingAToolYieldsNothingToABareHand(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 2, 2);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 2, 2);
    final BaseDoorBlock metal = blockNamed("netherite_door");
    final DoorStructure door =
        DoorStructurePlacer.place(context.getWorld(), metal, opening, true).orElseThrow();
    final ServerWorld world = context.getWorld();
    final PlayerEntity barehanded = context.createMockPlayer(GameMode.SURVIVAL);

    world
        .getBlockState(door.origin())
        .getBlock()
        .onBreak(world, door.origin(), world.getBlockState(door.origin()), barehanded);

    context.runAtTick(
        context.getTick() + 5,
        () -> {
          context.assertTrue(
              countDropped(context, door, metal) == 0,
              "A door that needs a pickaxe should yield nothing to a bare hand");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorNeedingAToolYieldsOneToTheRightTool(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 2, 2);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 2, 2);
    final BaseDoorBlock metal = blockNamed("netherite_door");
    final DoorStructure door =
        DoorStructurePlacer.place(context.getWorld(), metal, opening, true).orElseThrow();
    final ServerWorld world = context.getWorld();
    final PlayerEntity miner = context.createMockPlayer(GameMode.SURVIVAL);
    miner.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));

    world
        .getBlockState(door.origin())
        .getBlock()
        .onBreak(world, door.origin(), world.getBlockState(door.origin()), miner);

    context.runAtTick(
        context.getTick() + 5,
        () -> {
          context.assertTrue(
              countDropped(context, door, metal) == 1,
              "A netherite pickaxe should return exactly one netherite door");
          context.complete();
        });
  }

  private static void assertLosingTheFloorRemovesIt(final TestContext context, final int height) {
    final DoorStructure door = place(context, 2, height, true);
    final ServerWorld world = context.getWorld();

    world.setBlockState(door.origin().down(), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);

    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          !(world.getBlockState(pos).getBlock() instanceof DoorBlock),
          "A door " + height + " tall should fall with its floor, still standing at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorWithNoRoomToSwingRefusesToOpen(TestContext context) {
    final DoorStructure door = place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    final BlockPos blocked = door.swingOnlyPositions().get(0);

    world.setBlockState(blocked, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);
    final boolean swung = DoorStructureToggle.setOpen(world, door, true, null);

    context.assertTrue(!swung, "A leaf with nowhere to go should refuse to swing");
    context.assertTrue(
        world.getBlockState(blocked).isOf(Blocks.OBSIDIAN),
        "Refusing to swing should leave what is in the way alone");
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock
              && !world.getBlockState(pos).get(DoorBlock.OPEN),
          "A refused swing should leave the door shut and whole at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anOpeningWithNoRoomToSwingRefusesToPlace(TestContext context) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 3, 2);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 3, 2);
    final DoorStructure would =
        new DoorStructure(opening.origin(), FACING, 3, 2, DoorLeafSplit.leftLeafWidth(3, true));
    context
        .getWorld()
        .setBlockState(
            would.swingOnlyPositions().get(0), Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);

    final Optional<DoorStructure> placed =
        DoorStructurePlacer.place(context.getWorld(), blockNamed(STYLE), opening, true);

    context.assertTrue(placed.isEmpty(), "A door with nowhere to swing should refuse to place");
    context.assertTrue(
        DoorStructurePlacer.refusalFor(context.getWorld(), opening, true).orElseThrow()
            == RefusalReason.NO_ROOM_TO_SWING,
        "A blocked arc should name itself rather than any other refusal");
    for (final BlockPos pos : opening.positions()) {
      context.assertTrue(
          !(context.getWorld().getBlockState(pos).getBlock() instanceof DoorBlock),
          "A refused placement should leave no door block at " + pos);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void closingReclaimsADoorwayThatWasBuiltIntoWhileOpen(TestContext context) {
    final DoorStructure door = place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    DoorStructureToggle.setOpen(world, door, true, null);
    final BlockPos intruder = door.posAt(2, 0);
    world.setBlockState(intruder, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);

    final boolean closed = DoorStructureToggle.setOpen(world, door, false, null);

    context.assertTrue(closed, "A door must always be able to come back to its own doorway");
    for (final BlockPos pos : door.positions()) {
      context.assertTrue(
          world.getBlockState(pos).getBlock() instanceof DoorBlock,
          "Closing should reclaim the whole doorway, missing at " + pos);
    }
    context.runAtTick(
        context.getTick() + 5,
        () -> {
          context.assertTrue(
              countDropped(context, door, Blocks.OBSIDIAN.asItem()) == 1,
              "What was in the doorway should be returned rather than deleted");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aBlockedArcRefusesThePowerWithoutRecordingIt(TestContext context) {
    final DoorStructure door = place(context, 3, 2, true);
    final ServerWorld world = context.getWorld();
    final BlockPos blocked = door.swingOnlyPositions().get(0);
    final BlockPos lever = door.posAt(2, 0).offset(FACING.getOpposite());
    world.setBlockState(blocked, Blocks.OBSIDIAN.getDefaultState(), Block.NOTIFY_ALL);
    world.setBlockState(lever, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

    context.runAtTick(
        context.getTick() + 6,
        () -> {
          context.assertTrue(
              !DoorStructureToggle.isOpen(world, door), "A blocked arc should refuse the power");
          context.assertTrue(
              world.getBlockState(door.origin()).getBlock() instanceof DoorBlock
                  && !world.getBlockState(door.origin()).get(DoorBlock.POWERED),
              "A refused swing must not record itself as powered, or the door is stranded shut");
          context.assertTrue(
              world.getBlockState(blocked).isOf(Blocks.OBSIDIAN),
              "Refusing should leave what is in the arc alone");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void closingOverALiveSignalLeavesTheDoorTellingTheTruth(TestContext context) {
    final DoorStructure door = place(context, 3, 3, true);
    final ServerWorld world = context.getWorld();
    final BlockPos lever = door.posAt(2, 0).offset(FACING.getOpposite());
    world.setBlockState(lever, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);

    context.runAtTick(
        context.getTick() + 6,
        () -> {
          context.assertTrue(
              DoorStructureToggle.isOpen(world, door),
              "Power should open it first: origin="
                  + world.getBlockState(door.origin())
                  + " lever="
                  + world.getBlockState(lever)
                  + " arc="
                  + door.swingOnlyPositions().stream()
                      .map(at -> world.getBlockState(at).getBlock().toString())
                      .toList());
          world.setBlockState(
              door.posAt(1, 0), Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
          world.setBlockState(lever, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
          DoorStructureToggle.setOpen(world, door, false, null);
        });
    context.runAtTick(
        context.getTick() + 16,
        () -> {
          for (final BlockPos pos : door.positions()) {
            context.assertTrue(
                world.getBlockState(pos).getBlock() instanceof DoorBlock,
                "The door should have reclaimed its whole doorway, missing at " + pos);
          }
          context.assertTrue(
              !world.getBlockState(door.origin()).get(DoorBlock.POWERED),
              "A door that closed over a broken signal must not record itself as still powered");
          context.complete();
        });
  }

  private static void assertPlacesWholly(
      final TestContext context, final int width, final int height) {
    final DoorStructure door = place(context, width, height, true);
    final ServerWorld world = context.getWorld();

    context.assertTrue(door.size() == width * height, "The door should span the whole opening");
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < height; row++) {
        final BlockPos pos = door.posAt(column, row);
        final BlockState state = world.getBlockState(pos);
        context.assertTrue(state.getBlock() instanceof DoorBlock, "No door block at " + pos);
        context.assertTrue(
            state.get(BaseDoorBlock.SEGMENT) == DoorSegment.forRow(row, height),
            "Wrong segment at row "
                + row
                + " of "
                + height
                + ": got "
                + state.get(BaseDoorBlock.SEGMENT)
                + " half "
                + state.get(DoorBlock.HALF)
                + " structure "
                + DoorStructures.at(world, pos).isPresent());
        context.assertTrue(
            DoorStructures.at(world, pos).isPresent(), "Every part should resolve its structure");
      }
    }
    context.complete();
  }

  private static void assertSplitsAsDocumented(final TestContext context, final int width) {
    final DoorStructure door = place(context, width, 2, true);
    final int expectedLeft = DoorLeafSplit.leftLeafWidth(width, true);

    context.assertTrue(
        door.leftLeafWidth() == expectedLeft,
        "Width " + width + " should split " + expectedLeft + " and " + (width - expectedLeft));
    for (int column = 0; column < width; column++) {
      context.assertTrue(
          context.getWorld().getBlockState(door.posAt(column, 0)).get(DoorBlock.HINGE)
              == door.hingeForColumn(column),
          "Column " + column + " carries the hinge its leaf implies");
    }
    context.complete();
  }

  private static void assertOpensFrom(final TestContext context, final String where) {
    final DoorStructure door = place(context, 3, 3, true);
    final BlockPos clicked =
        switch (where) {
          case "bottomleft" -> door.posAt(0, 0);
          case "topright" -> door.posAt(2, 2);
          default -> door.posAt(1, 1);
        };

    final ActionResult result = interactAt(context, clicked);

    context.assertTrue(
        result == ActionResult.SUCCESS, "Using " + where + " should claim the interaction");

    for (final BlockPos pos : door.openPositions()) {
      context.assertTrue(
          context.getWorld().getBlockState(pos).getBlock() instanceof DoorBlock
              && context.getWorld().getBlockState(pos).get(DoorBlock.OPEN),
          "Using " + where + " should swing the whole leaf, missing at " + pos);
    }
    context.complete();
  }

  private static DoorStructure place(
      final TestContext context, final int width, final int height, final boolean splitting) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, width, height);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, width, height);
    return DoorStructurePlacer.place(context.getWorld(), blockNamed(STYLE), opening, splitting)
        .orElseThrow(
            () -> new IllegalStateException("Placement failed for " + width + "x" + height));
  }

  private static ActionResult useItemAt(
      final TestContext context, final ItemStack stack, final BlockPos absolutePos) {
    return DoorTestSupport.placeDoorItem(context, stack, absolutePos, FACING);
  }

  private static ActionResult interactAt(final TestContext context, final BlockPos absolutePos) {
    return blockNamed(STYLE)
        .getInteractionPipeline()
        .resolve(
            new DoorInteractionContext(
                context.getWorld(),
                absolutePos,
                context.getWorld().getBlockState(absolutePos),
                DoorTestSupport.survivalPlayer(context),
                new BlockHitResult(
                    Vec3d.ofCenter(absolutePos), Direction.NORTH, absolutePos, false)));
  }

  private static int countDropped(
      final TestContext context, final DoorStructure door, final BaseDoorBlock of) {
    return countDropped(context, door, of.asItem());
  }

  private static int countDropped(
      final TestContext context, final DoorStructure door, final Item of) {
    int found = 0;
    for (final ItemEntity item :
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                new Box(door.origin()).expand(6.0),
                entity -> entity.getStack().getItem() == of)) {
      found += item.getStack().getCount();
    }
    return found;
  }

  private static BaseDoorBlock blockNamed(final String style) {
    return DoorTestSupport.multiBlockDoorNamed(style);
  }

  private TestFunction test(final String name, final Consumer<TestContext> body) {
    return test(name, TICK_LIMIT, body);
  }

  private TestFunction test(
      final String name, final int tickLimit, final Consumer<TestContext> body) {
    return new TestFunction(BATCH, BATCH + "." + name, TEMPLATE, tickLimit, 0L, true, body);
  }
}
