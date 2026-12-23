package com.grahambartley.heistcraft.gametest.downed;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.vault.bag.LootBagEntity;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CraftRequestC2SPacket;
import net.minecraft.network.packet.c2s.play.PickFromInventoryC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class DownedLimitsGameTest implements FabricGameTest {

  private static final String BATCH = "DownedLimitsGameTest";
  private static final int LIMIT = 200;
  private static final int LATER_BLOW = DownedPair.CAN_BE_HURT + 20;
  private static final int PACK_SLOT = 20;

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerFiresOnlyAOneHandedGun(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    hurt.setStackInHand(Hand.MAIN_HAND, FirearmTestSupport.loaded(Firearm.SERVICE_PISTOL));
    pair.at(DownedPair.CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          context.assertEquals(
              GunShooting.fire(context.getWorld(), hurt, Hand.MAIN_HAND, 0.0f, null),
              GunShooting.Outcome.FIRED,
              "outcome of a pistol shot while downed");
          hurt.getInventory()
              .setStack(
                  hurt.getInventory().selectedSlot, FirearmTestSupport.loaded(Firearm.CARBINE));
          context.assertTrue(
              GunShooting.fire(context.getWorld(), hurt, Hand.MAIN_HAND, 0.0f, null)
                  != GunShooting.Outcome.FIRED,
              "A downed player should not fire a two-handed gun");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCanDoNothingElse(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final int slot = hurt.getInventory().selectedSlot;
    hurt.getInventory().setStack(slot, new ItemStack(Items.STONE, 5));
    pair.at(DownedPair.CAN_BE_HURT, pair::kill);
    pair.at(
        LATER_BLOW,
        () -> {
          context.assertTrue(hurt.getMainHandStack().isEmpty(), "Their hands should be empty");
          hurt.networkHandler.onPlayerAction(
              new PlayerActionC2SPacket(
                  PlayerActionC2SPacket.Action.DROP_ALL_ITEMS, BlockPos.ORIGIN, Direction.DOWN));
          final BlockPos floor = hurt.getBlockPos().down();
          context.assertEquals(
              hurt.interactionManager.interactBlock(
                  hurt,
                  context.getWorld(),
                  hurt.getInventory().getStack(slot),
                  Hand.MAIN_HAND,
                  new BlockHitResult(Vec3d.ofCenter(floor), Direction.UP, floor, false)),
              ActionResult.FAIL,
              "result of using a block while downed");
          hurt.heal(4.0f);
          context.assertEquals(hurt.getHealth(), Downed.HEALTH, "health after healing");
          context.assertEquals(
              hurt.getInventory().getStack(slot).getCount(), 5, "stones they still carry");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerPicksNothingUp(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    final LootBagEntity bag =
        LootBagEntity.thrown(context.getWorld(), pair.mate(), new ItemStack(LootBags.item()));
    final ItemEntity bread =
        new ItemEntity(
            context.getWorld(), hurt.getX(), hurt.getY(), hurt.getZ(), new ItemStack(Items.BREAD));
    bread.resetPickupDelay();
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          bag.setPosition(hurt.getPos());
          context.getWorld().spawnEntity(bag);
          context.getWorld().spawnEntity(bread);
          hurt.playerTick();
          context.assertTrue(hurt.getInventory().isEmpty(), "They should pick nothing up");
          context.assertTrue(!bag.isRemoved() && !bread.isRemoved(), "Both should still lie there");
          bag.discard();
          bread.discard();
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCannotClimbOrGlide(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final ServerPlayerEntity hurt = pair.hurt();
    context.setBlockState(VaultTestRig.INSIDE, Blocks.VINE.getDefaultState());
    hurt.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA));
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          context.assertTrue(hurt.isClimbing(), "The vine should be climbable at first");
          hurt.setOnGround(false);
          context.assertTrue(hurt.checkFallFlying(), "The elytra should open at first");
          pair.kill();
          context.assertTrue(!hurt.isClimbing(), "A downed player should not climb");
          context.assertTrue(!hurt.checkFallFlying(), "A downed player should not glide");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCannotJumpRideOrEatToHeal(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final Entity cart = context.spawnEntity(EntityType.MINECART, VaultTestRig.INSIDE.east());
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.mate().setHealth(6.0f);
          pair.kill();
          for (final ServerPlayerEntity player : List.of(pair.mate(), pair.hurt())) {
            final boolean standing = player == pair.mate();
            player.setVelocity(Vec3d.ZERO);
            player.jump();
            context.assertEquals(player.getVelocity().y > 0.0, standing, "whether they jump");
            context.assertEquals(player.canFoodHeal(), standing, "whether food heals them");
            context.assertEquals(player.startRiding(cart, true), standing, "whether they ride");
            player.stopRiding();
          }
          cart.discard();
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCannotMoveTheirItems(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          assertItemsMove(context, pair.mate(), true);
          assertItemsMove(context, pair.hurt(), false);
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerMovesThroughWaterAtThirtyPercent(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final BlockPos pool = VaultTestRig.INSIDE.east();
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          context.setBlockState(pool, Blocks.WATER.getDefaultState());
          context.setBlockState(pool.up(), Blocks.WATER.getDefaultState());
          final ServerPlayerEntity standing = pair.mate();
          final ServerPlayerEntity downed = pair.hurt();
          final Vec3d drift = swum(context, standing, pool, 0.0f, false);
          final double along = swum(context, standing, pool, 1.0f, false).horizontalLength();
          final double up = swum(context, standing, pool, 0.0f, true).y - drift.y;
          context.assertTrue(along > 0.0 && up > 0.0, "A standing player should swim");
          assertNear(
              context,
              swum(context, downed, pool, 1.0f, false).horizontalLength() / along,
              "share of swimming speed");
          assertNear(
              context,
              (swum(context, downed, pool, 0.0f, true).y - drift.y) / up,
              "share of rising speed");
          context.setBlockState(pool, Blocks.AIR.getDefaultState());
          context.setBlockState(pool.up(), Blocks.AIR.getDefaultState());
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerSteersAFallAtThirtyPercent(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          final double standing = steered(context, pair.mate());
          context.assertTrue(standing > 0.0, "A standing player should steer as they fall");
          assertNear(
              context, steered(context, pair.hurt()) / standing, "share of steering in the air");
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCannotClimbSnow(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final BlockPos snow = VaultTestRig.INSIDE.east();
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          context.setBlockState(snow, Blocks.POWDER_SNOW.getDefaultState());
          context.assertTrue(
              climbsSnow(context, pair.mate(), snow), "Leather boots should climb powder snow");
          context.assertTrue(
              !climbsSnow(context, pair.hurt(), snow), "A downed player should not climb it");
          context.setBlockState(snow, Blocks.AIR.getDefaultState());
          pair.finish();
        });
  }

  @GameTest(templateName = VaultTestRig.TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDownedPlayerCannotHopOutOfWater(TestContext context) {
    final DownedPair pair = DownedPair.inside(context);
    final BlockPos pool = VaultTestRig.INSIDE.east();
    final BlockPos ledge = pool.south();
    pair.at(
        DownedPair.CAN_BE_HURT,
        () -> {
          pair.kill();
          context.setBlockState(pool, Blocks.WATER.getDefaultState());
          context.setBlockState(ledge, Blocks.STONE.getDefaultState());
          context.assertTrue(
              hopped(context, pair.mate(), pool), "A standing player should hop onto the ledge");
          context.assertTrue(
              !hopped(context, pair.hurt(), pool), "A downed player should stay in the water");
          context.setBlockState(pool, Blocks.AIR.getDefaultState());
          context.setBlockState(ledge, Blocks.AIR.getDefaultState());
          pair.finish();
        });
  }

  private static void assertItemsMove(
      final TestContext context, final ServerPlayerEntity player, final boolean moves) {
    final PlayerInventory pack = player.getInventory();
    final RecipeEntry<?> sticks =
        context.getWorld().getRecipeManager().get(Identifier.ofVanilla("stick")).orElseThrow();
    player.unlockRecipes(List.of(sticks));
    pack.setStack(PACK_SLOT, new ItemStack(Items.OAK_PLANKS, 8));
    player.networkHandler.onCraftRequest(
        new CraftRequestC2SPacket(player.playerScreenHandler.syncId, sticks, false));
    context.assertEquals(
        !player.playerScreenHandler.getCraftingInput().isEmpty(), moves, "whether a recipe fills");
    pack.setStack(PACK_SLOT, new ItemStack(Items.BREAD));
    player.networkHandler.onPickFromInventory(new PickFromInventoryC2SPacket(PACK_SLOT));
    context.assertEquals(pack.getStack(PACK_SLOT).isEmpty(), moves, "whether an item is picked");
    pack.setStack(PACK_SLOT, new ItemStack(Items.BREAD));
    player.playerScreenHandler.onSlotClick(PACK_SLOT, 0, SlotActionType.PICKUP, player);
    context.assertEquals(pack.getStack(PACK_SLOT).isEmpty(), moves, "whether a click takes it");
    player.playerScreenHandler.setCursorStack(ItemStack.EMPTY);
  }

  private static Vec3d swum(
      final TestContext context,
      final ServerPlayerEntity like,
      final BlockPos pool,
      final float forward,
      final boolean rising) {
    final PlayerEntity swimmer = swimmer(context, like, pool);
    swimmer.forwardSpeed = forward;
    swimmer.setJumping(rising);
    swimmer.tickMovement();
    return swimmer.getVelocity();
  }

  private static boolean hopped(
      final TestContext context, final ServerPlayerEntity like, final BlockPos pool) {
    final PlayerEntity swimmer = swimmer(context, like, pool);
    swimmer.setPosition(swimmer.getPos().add(0.0, 0.0, 0.2));
    swimmer.setVelocity(0.0, 0.0, 0.1);
    swimmer.tickMovement();
    context.assertTrue(swimmer.horizontalCollision, "They should be against the ledge");
    return swimmer.getVelocity().y > 0.2;
  }

  private static double steered(final TestContext context, final ServerPlayerEntity like) {
    final PlayerEntity falling = moving(context, like, VaultTestRig.INSIDE.east().up());
    falling.setOnGround(false);
    falling.travel(new Vec3d(0.0, 0.0, 1.0));
    return falling.getVelocity().horizontalLength();
  }

  private static boolean climbsSnow(
      final TestContext context, final ServerPlayerEntity like, final BlockPos snow) {
    final PlayerEntity climber = moving(context, like, snow);
    climber.equipStack(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
    climber.setJumping(true);
    return climber.applyMovementInput(Vec3d.ZERO, 1.0f).y > 0.0;
  }

  private static PlayerEntity moving(
      final TestContext context, final ServerPlayerEntity like, final BlockPos at) {
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    player.getAttributes().setFrom(like.getAttributes());
    player.setPosition(Vec3d.ofBottomCenter(context.getAbsolutePos(at)));
    return player;
  }

  private static PlayerEntity swimmer(
      final TestContext context, final ServerPlayerEntity like, final BlockPos pool) {
    final PlayerEntity swimmer = moving(context, like, pool);
    swimmer.setPosition(Vec3d.ofBottomCenter(context.getAbsolutePos(pool)).add(0.0, 0.5, 0.0));
    swimmer.baseTick();
    context.assertTrue(swimmer.isTouchingWater(), "They should be in the water");
    swimmer.setVelocity(Vec3d.ZERO);
    return swimmer;
  }

  private static void assertNear(final TestContext context, final double share, final String what) {
    context.assertTrue(Math.abs(share - 0.3) < 1.0e-3, what + " was " + share);
  }
}
