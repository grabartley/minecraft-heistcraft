package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.block.PetDoorBlock;
import com.grahambartley.heistcraft.block.PetFlap;
import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.pet.PetFlapColumn;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class PetDoorGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final String BATCH = "pet-doors";
  private static final int TICK_LIMIT = 40;
  private static final int WALK_TICK_LIMIT = 200;
  private static final double WALK_STEP = 0.15;
  private static final String STYLE = "pet_door";
  private static final Direction FACING = Direction.NORTH;
  private static final int WIDTH = 3;
  private static final int HEIGHT = 2;
  private static final int SIDE_DISTANCE = 2;
  private static final int SETTLE_TICKS = 10;

  private static DoorStructure place(final TestContext context) {
    final BlockPos origin =
        context.getAbsolutePos(DoorTestSupport.buildWall(context, FACING, WIDTH, HEIGHT));
    final ActionResult placed =
        DoorTestSupport.placeDoorItem(
            context, new ItemStack(DoorTestSupport.doorNamed(STYLE)), origin, FACING);
    context.assertTrue(placed == ActionResult.SUCCESS, "the pet door should place");
    return DoorStructures.at(context.getWorld(), origin).orElseThrow();
  }

  private static BlockPos flap(final DoorStructure door) {
    return door.posAt(PetFlapColumn.of(door.width(), door.facing()), 0);
  }

  private static <T extends MobEntity> T spawnBeside(
      final TestContext context,
      final EntityType<T> type,
      final DoorStructure door,
      final Direction side) {
    return context.spawnEntity(
        type, DoorTestSupport.relative(context, flap(door).offset(side, SIDE_DISTANCE)));
  }

  private static void tame(final TestContext context, final TameableEntity pet) {
    final ServerPlayerEntity owner = context.createMockCreativeServerPlayerInWorld();
    owner.refreshPositionAndAngles(pet.getX(), pet.getY(), pet.getZ(), 0.0f, 0.0f);
    pet.setOwnerUuid(owner.getUuid());
    pet.setTamed(true, true);
    pet.setSitting(false);
  }

  private static boolean collidesWith(
      final TestContext context, final DoorStructure door, final Entity entity) {
    final BlockPos pos = flap(door);
    return !context
        .getWorld()
        .getBlockState(pos)
        .getCollisionShape(context.getWorld(), pos, ShapeContext.of(entity))
        .isEmpty();
  }

  private static boolean pathsThroughTheFlap(
      final TestContext context, final DoorStructure door, final MobEntity mob) {
    final BlockPos goal = flap(door).offset(FACING, SIDE_DISTANCE);
    final Path path = mob.getNavigation().findPathTo(goal, 0);
    if (path == null || !path.reachesTarget()) {
      return false;
    }
    for (int index = 0; index < path.getLength(); index++) {
      if (path.getNodePos(index).equals(flap(door))) {
        return true;
      }
    }
    return false;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theFlapSitsAtTheFootOfTheCentreColumn(final TestContext context) {
    final DoorStructure door = place(context);

    for (int column = 0; column < door.width(); column++) {
      for (int row = 0; row < door.height(); row++) {
        final BlockState cell = context.getWorld().getBlockState(door.posAt(column, row));
        final boolean expected = row == 0 && column == 1;
        context.assertTrue(
            cell.get(PetDoorBlock.FLAP).isFlap() == expected,
            "column "
                + column
                + " row "
                + row
                + (expected ? " should" : " should not")
                + " carry the flap");
      }
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aTamedWolfAndATamedCatPassTheFlap(final TestContext context) {
    final DoorStructure door = place(context);
    final WolfEntity wolf = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    final CatEntity cat = spawnBeside(context, EntityType.CAT, door, FACING.getOpposite());
    tame(context, wolf);
    tame(context, cat);

    context.assertFalse(collidesWith(context, door, wolf), "a tamed wolf should pass the flap");
    context.assertFalse(collidesWith(context, door, cat), "a tamed cat should pass the flap");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aTamedPetOutsideVanillasPetClassPassesTheFlap(final TestContext context) {
    final DoorStructure door = place(context);
    final HorseEntity foal = spawnBeside(context, EntityType.HORSE, door, FACING.getOpposite());
    foal.setBaby(true);
    foal.setOwnerUuid(context.createMockCreativeServerPlayerInWorld().getUuid());

    context.assertFalse(collidesWith(context, door, foal), "a tamed foal should pass the flap");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUntamedAnimalOutsideVanillasPetClassMeetsAClosedDoor(final TestContext context) {
    final DoorStructure door = place(context);
    final HorseEntity foal = spawnBeside(context, EntityType.HORSE, door, FACING.getOpposite());
    foal.setBaby(true);

    context.assertTrue(collidesWith(context, door, foal), "an untamed foal should meet the door");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anythingElseMeetsAClosedDoor(final TestContext context) {
    final DoorStructure door = place(context);
    final WolfEntity wild = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    final MobEntity zombie = spawnBeside(context, EntityType.ZOMBIE, door, FACING.getOpposite());
    final PlayerEntity player = DoorTestSupport.survivalPlayer(context);

    context.assertTrue(collidesWith(context, door, wild), "an untamed wolf should not pass");
    context.assertTrue(collidesWith(context, door, zombie), "a zombie should not pass");
    context.assertTrue(collidesWith(context, door, player), "a player should not pass");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void onlyTheFlapLetsAPetThrough(final TestContext context) {
    final DoorStructure door = place(context);
    final WolfEntity wolf = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    tame(context, wolf);
    final BlockPos beside = door.posAt(0, 0);

    context.assertFalse(
        context
            .getWorld()
            .getBlockState(beside)
            .getCollisionShape(context.getWorld(), beside, ShapeContext.of(wolf))
            .isEmpty(),
        "the rest of the door should stay solid to a pet");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockedPetDoorKeepsPetsIn(final TestContext context) {
    final DoorStructure door = place(context);
    LockTestSupport.fit(context, DoorTestSupport.relative(context, door.origin()), true);
    final WolfEntity wolf = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    tame(context, wolf);

    context.assertTrue(collidesWith(context, door, wolf), "a locked door should stop the wolf");
    context.runAtTick(
        SETTLE_TICKS,
        () -> {
          context.assertFalse(
              pathsThroughTheFlap(context, door, wolf), "nor let it plan a way through");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aTamedPetPlansItsWayThroughTheFlap(final TestContext context) {
    final DoorStructure door = place(context);
    final WolfEntity tamed = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    final WolfEntity wild = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    tame(context, tamed);

    context.runAtTick(
        SETTLE_TICKS,
        () -> {
          context.assertTrue(
              pathsThroughTheFlap(context, door, tamed),
              "a tamed wolf should path through the flap");
          context.assertFalse(
              pathsThroughTheFlap(context, door, wild),
              "an untamed wolf should find no way through");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = WALK_TICK_LIMIT)
  public void aTamedWolfWalksThroughTheShutDoor(final TestContext context) {
    final DoorStructure door = place(context);
    final WolfEntity wolf = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());
    tame(context, wolf);
    wolf.setAiDisabled(true);
    final Vec3d step = Vec3d.of(FACING.getVector()).multiply(WALK_STEP);
    final ServerWorld world = context.getWorld();

    context.runAtEveryTick(
        () -> {
          wolf.move(MovementType.SELF, step);
          if (wolf.getBlockPos().getZ() < flap(door).getZ()) {
            context.assertFalse(
                DoorStructureToggle.isOpen(world, door), "the door itself never opened");
            context.complete();
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void theFlapSwingsAsAPetPassesAndSettlesAfter(final TestContext context) {
    final DoorStructure door = place(context);
    final ServerWorld world = context.getWorld();
    final BlockPos flap = flap(door);
    final WolfEntity wolf =
        context.spawnEntity(EntityType.WOLF, DoorTestSupport.relative(context, flap));
    tame(context, wolf);
    final long[] swungAt = {-1};

    context.runAtEveryTick(
        () -> {
          final PetFlap pose = world.getBlockState(flap).get(PetDoorBlock.FLAP);
          if (swungAt[0] < 0 && pose.isSwinging()) {
            swungAt[0] = context.getTick();
            wolf.discard();
          }
          if (swungAt[0] >= 0
              && context.getTick() > swungAt[0] + PetDoorBlock.FLAP_SETTLE_TICKS * 2
              && pose == PetFlap.SHUT) {
            context.complete();
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 80)
  public void theFlapRustlesAsItSwings(final TestContext context) {
    final DoorStructure door = place(context);
    final BlockPos flap = DoorTestSupport.relative(context, flap(door));
    final ConnectedTestPlayer listener = KnockTestSupport.listener(context, flap.south(2));
    final WolfEntity wolf = context.spawnEntity(EntityType.WOLF, flap);
    tame(context, wolf);
    final String rustle = Registries.SOUND_EVENT.getId(PetDoorBlock.flapSound()).toString();

    context.runAtEveryTick(
        () -> {
          if (KnockTestSupport.soundsHeardAt(context, listener, flap).contains(rustle)) {
            ConnectedTestPlayer.finish(context, listener.player());
          }
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void openedByHandItIsAnOrdinaryOpenDoor(final TestContext context) {
    final DoorStructure door = place(context);
    final WolfEntity wild = spawnBeside(context, EntityType.WOLF, door, FACING.getOpposite());

    DoorStructureToggle.setOpen(context.getWorld(), door, true, null);

    context.assertTrue(DoorStructureToggle.isOpen(context.getWorld(), door), "it should open");
    context.assertTrue(
        context.getWorld().getBlockState(door.openPosAt(1, 0)).get(PetDoorBlock.FLAP)
            == PetFlap.SHUT,
        "the flap should stay drawn on the open door, resting");
    context.runAtTick(
        DoorTestSupport.settledAfterLongestSwing(
            context.getWorld().getBlockState(door.origin()).getBlock()),
        () -> {
          context.assertTrue(
              context.getWorld().getBlockState(door.posAt(1, 0)).isAir(),
              "the doorway should be clear for anyone once turned");
          context.assertTrue(wild.isAlive(), "nothing is hurt");
          context.complete();
        });
  }
}
