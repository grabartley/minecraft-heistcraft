package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.DrawbridgeDoorBlock;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.pet.PetFlapColumn;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class AdvancementDoorKindGameTest implements FabricGameTest {

  private static final String BATCH = "advancement-door-kinds";
  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final Direction FACING = Direction.NORTH;
  private static final int TICK_LIMIT = 80;
  private static final int DECK_LENGTH = 3;
  private static final int WIDTH = 3;
  private static final int TOO_FAR = 20;
  private static final String CROSSED = "moat_ivated";
  private static final String WATCHED = "whos_a_good_door";

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void walkingTheDeckOverWaterIsMoatIvated(TestContext context) {
    final DoorStructure bridge = loweredBridge(context, true);
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).inSurvival().player();

    context.runAtTick(
        settled(),
        () -> {
          walk(context, player, bridge, 0, DECK_LENGTH - 1);
          context.assertTrue(
              AdvancementTestSupport.earned(context, player, CROSSED),
              "Walking the whole deck over water should earn Moat-ivated");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void walkingHalfTheDeckIsNotACrossing(TestContext context) {
    final DoorStructure bridge = loweredBridge(context, true);
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).inSurvival().player();

    context.runAtTick(
        settled(),
        () -> {
          walk(context, player, bridge, 0, DECK_LENGTH - 2);
          context.assertFalse(
              AdvancementTestSupport.earned(context, player, CROSSED),
              "The far end of the deck was never reached");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void crossingDryLandIsNotMoatIvated(TestContext context) {
    final DoorStructure bridge = loweredBridge(context, false);
    final ServerPlayerEntity player = ConnectedTestPlayer.join(context).inSurvival().player();

    context.runAtTick(
        settled(),
        () -> {
          walk(context, player, bridge, 0, DECK_LENGTH - 1);
          context.assertFalse(
              AdvancementTestSupport.earned(context, player, CROSSED),
              "There was no moat under that bridge");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerInSightOfThePetFlapEarnsWhosAGoodDoor(TestContext context) {
    final BlockPos flap = petDoorFlap(context);
    final ServerPlayerEntity player = watcherAt(context, flap.offset(FACING, 3));

    tamedPetThrough(context, flap, player);

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, WATCHED),
        "A player watching the flap should earn Who's A Good Door?");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerBehindAWallSeesNoPet(TestContext context) {
    final BlockPos flap = petDoorFlap(context);
    final BlockPos where = flap.offset(FACING, 3);
    final ServerPlayerEntity player = watcherAt(context, where);
    final BlockPos between = DoorTestSupport.relative(context, flap.offset(FACING, 1));
    context.setBlockState(between, Blocks.STONE);
    context.setBlockState(between.up(), Blocks.STONE);

    tamedPetThrough(context, flap, player);

    context.assertFalse(
        AdvancementTestSupport.earned(context, player, WATCHED),
        "A wall in the way should hide the pet");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlayerTooFarAwaySeesNoPet(TestContext context) {
    final BlockPos flap = petDoorFlap(context);
    final ServerPlayerEntity player = watcherAt(context, flap.offset(FACING, 3));
    player.setPosition(Vec3d.ofBottomCenter(flap.offset(FACING, TOO_FAR)));

    tamedPetThrough(context, flap, player);

    context.assertFalse(
        AdvancementTestSupport.earned(context, player, WATCHED), "That is too far to see the flap");
    ConnectedTestPlayer.finish(context, player);
  }

  private static DoorStructure loweredBridge(final TestContext context, final boolean overWater) {
    final BlockPos origin = DoorTestSupport.buildWall(context, FACING, 1, DECK_LENGTH);
    final Opening opening = new Opening(context.getAbsolutePos(origin), FACING, 1, DECK_LENGTH);
    final DrawbridgeDoorBlock block =
        (DrawbridgeDoorBlock) DoorTestSupport.doorNamed("drawbridge_door");
    final ServerWorld world = context.getWorld();
    final DoorStructure bridge =
        DoorStructurePlacer.place(
                world, block, block.planStructure(world, opening, true, opening.origin()))
            .orElseThrow(() -> new IllegalStateException("the drawbridge should place"));
    if (overWater) {
      for (int row = 1; row < DECK_LENGTH; row++) {
        final BlockPos below = bridge.openPosAt(0, row).down();
        context.setBlockState(DoorTestSupport.relative(context, below), Blocks.WATER);
      }
    }
    DoorStructureToggle.setOpen(world, bridge, true, null);
    return bridge;
  }

  private static void walk(
      final TestContext context,
      final ServerPlayerEntity player,
      final DoorStructure bridge,
      final int fromRow,
      final int toRow) {
    final ServerWorld world = context.getWorld();
    player.setOnGround(true);
    for (int row = fromRow; row <= toRow; row++) {
      final BlockPos cell = bridge.openPosAt(0, row);
      world.getBlockState(cell).onEntityCollision(world, cell, player);
    }
  }

  private static BlockPos petDoorFlap(final TestContext context) {
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, WIDTH, 2));
    DoorTestSupport.placeDoorItem(
        context, new ItemStack(DoorTestSupport.doorNamed("pet_door")), origin, FACING);
    final DoorStructure door = DoorStructures.at(context.getWorld(), origin).orElseThrow();
    return door.posAt(PetFlapColumn.of(door.width(), door.facing()), 0);
  }

  private static ServerPlayerEntity watcherAt(final TestContext context, final BlockPos absolute) {
    return ConnectedTestPlayer.join(context)
        .standingAt(context, DoorTestSupport.relative(context, absolute))
        .inSurvival()
        .player();
  }

  private static void tamedPetThrough(
      final TestContext context, final BlockPos flap, final ServerPlayerEntity owner) {
    final ServerWorld world = context.getWorld();
    final WolfEntity wolf =
        context.spawnEntity(EntityType.WOLF, DoorTestSupport.relative(context, flap));
    wolf.setAiDisabled(true);
    wolf.setOwnerUuid(owner.getUuid());
    wolf.setTamed(true, true);
    world.getBlockState(flap).onEntityCollision(world, flap, wolf);
  }

  private static int settled() {
    return DoorTestSupport.settledAfterLongestSwing(DoorTestSupport.doorNamed("drawbridge_door"));
  }
}
