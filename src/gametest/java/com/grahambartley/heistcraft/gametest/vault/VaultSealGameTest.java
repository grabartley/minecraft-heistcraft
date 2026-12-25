package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.seal.SealedDoorKeeper;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class VaultSealGameTest implements FabricGameTest {

  private static final long LONG_AGO = -100L;
  private static final BlockPos OUT_OF_REACH = BlockPos.ORIGIN.north(VaultSite.NEARBY + 1);
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-seal";
  private static final int FAST = 40;
  private static final int SLOW = 120;
  private static final BlockPos CONTROL = new BlockPos(6, 1, 2);
  private static final BlockPos NEAR_WALL = new BlockPos(6, 1, 3);

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ServerPlayerEntity survivor(final TestContext context, final BlockPos pos) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, pos).player();
  }

  private static void assertControlGone(final TestContext context) {
    context.assertTrue(
        !context.getBlockState(CONTROL).isOf(Blocks.DIRT), "The blast never happened");
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aPickaxeBreaksNothing(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));
    final BlockPos shell = context.getAbsolutePos(VaultTestRig.SHELL);
    for (final BlockPos target : List.of(shell, rig.door().origin())) {
      player.interactionManager.processBlockBreakingAction(
          target,
          PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
          Direction.SOUTH,
          context.getWorld().getTopY(),
          0);
    }
    context.waitAndRun(
        20,
        () -> {
          for (final BlockPos target : List.of(shell, rig.door().origin())) {
            player.interactionManager.processBlockBreakingAction(
                target,
                PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
                Direction.SOUTH,
                context.getWorld().getTopY(),
                1);
          }
          rig.assertSealed();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void tntLeavesTheVaultIntact(TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(CONTROL, Blocks.DIRT);
    final TntEntity tnt = context.spawnEntity(EntityType.TNT, NEAR_WALL);
    tnt.setFuse(2);
    context.waitAndRun(
        12,
        () -> {
          assertControlGone(context);
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = SLOW)
  public void aCreeperLeavesTheVaultIntact(TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(CONTROL, Blocks.DIRT);
    final CreeperEntity creeper = context.spawnEntity(EntityType.CREEPER, NEAR_WALL);
    creeper.ignite();
    context.waitAndRun(
        50,
        () -> {
          assertControlGone(context);
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-seal-wither", tickLimit = SLOW)
  public void aWitherLeavesTheVaultIntact(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos beside = new BlockPos(6, 2, 2);
    context.setBlockState(beside, Blocks.DIRT);
    final WitherEntity wither = context.spawnEntity(EntityType.WITHER, new BlockPos(6, 2, 3));
    wither.setNoGravity(true);
    wither.setInvulTimer(0);
    final Vec3d held = wither.getPos();
    context.runAtEveryTick(() -> wither.refreshPositionAfterTeleport(held));
    wither.damage(context.getWorld().getDamageSources().generic(), 1.0f);
    context.waitAndRun(
        30,
        () -> {
          context.assertTrue(
              !context.getBlockState(beside).isOf(Blocks.DIRT), "The wither never broke anything");
          wither.discard();
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void witherAndDragonTagsCoverEverySealedBlock(TestContext context) {
    final VaultTestRig rig = rig(context);
    for (final Block block : VaultBlocks.shells()) {
      final BlockState state = block.getDefaultState();
      context.assertTrue(state.isIn(BlockTags.WITHER_IMMUNE), block + " is not wither immune");
      context.assertTrue(state.isIn(BlockTags.DRAGON_IMMUNE), block + " is not dragon immune");
      context.assertTrue(!WitherEntity.canDestroy(state), block + " can be destroyed");
    }
    final BlockState door = VaultBlocks.sealedDoor().getDefaultState();
    context.assertTrue(door.isIn(BlockTags.WITHER_IMMUNE), "The door is not wither immune");
    context.assertTrue(door.isIn(BlockTags.DRAGON_IMMUNE), "The door is not dragon immune");
    rig.finish();
  }

  private void pushAt(final TestContext context, final Block piston) {
    final VaultTestRig rig = rig(context);
    final BlockPos atShell = new BlockPos(7, 2, 3);
    context.setBlockState(
        atShell, piston.getDefaultState().with(PistonBlock.FACING, Direction.SOUTH));
    final BlockPos beforeDoor = DoorTestSupport.WALL_CENTRE.north();
    context.setBlockState(
        beforeDoor, piston.getDefaultState().with(PistonBlock.FACING, Direction.SOUTH));
    context.setBlockState(atShell.north(), Blocks.REDSTONE_BLOCK);
    context.setBlockState(beforeDoor.north(), Blocks.REDSTONE_BLOCK);
    context.waitAndRun(
        8,
        () -> {
          context.assertTrue(
              !context.getBlockState(atShell).get(PistonBlock.EXTENDED),
              "The piston should not extend into a shell");
          context.assertTrue(
              !context.getBlockState(beforeDoor).get(PistonBlock.EXTENDED),
              "The piston should not extend into the door, found "
                  + context.getBlockState(beforeDoor.south())
                  + " for "
                  + beforeDoor);
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aPistonCannotMoveTheSeal(TestContext context) {
    pushAt(context, Blocks.PISTON);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = SLOW)
  public void anEndermanCannotHoldAnyOfIt(TestContext context) {
    final VaultTestRig rig = rig(context);
    final EndermanEntity enderman = context.spawnEntity(EntityType.ENDERMAN, NEAR_WALL);
    for (final Block block : VaultBlocks.shells()) {
      context.assertTrue(
          !block.getDefaultState().isIn(BlockTags.ENDERMAN_HOLDABLE), block + " is holdable");
    }
    context.assertTrue(
        !VaultBlocks.sealedDoor().getDefaultState().isIn(BlockTags.ENDERMAN_HOLDABLE),
        "The door is holdable");
    context.waitAndRun(
        60,
        () -> {
          context.assertTrue(enderman.getCarriedBlock() == null, "The enderman took something");
          enderman.discard();
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void fireCannotCatchOnIt(TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(NEAR_WALL, Blocks.FIRE);
    for (final Block block : VaultBlocks.shells()) {
      context.assertTrue(!block.getDefaultState().isBurnable(), block + " burns");
      context.assertTrue(
          FlammableBlockRegistry.getDefaultInstance().get(block).getBurnChance() == 0,
          block + " has a burn chance");
    }
    context.assertTrue(!VaultBlocks.sealedDoor().getDefaultState().isBurnable(), "The door burns");
    context.waitAndRun(
        10,
        () -> {
          rig.assertSealed();
          rig.finish();
        });
  }

  private void pourAt(final TestContext context, final Block fluid) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(new BlockPos(5, 1, 2), fluid);
    context.waitAndRun(
        30,
        () -> {
          for (int x = 0; x <= 8; x++) {
            context.assertTrue(
                context.getBlockState(new BlockPos(x, 1, 5)).isAir(),
                "Fluid got past the seal at x=" + x);
          }
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void waterStopsAtTheSeal(TestContext context) {
    pourAt(context, Blocks.WATER);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = SLOW)
  public void anEnderPearlStopsAtTheDoor(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    final EnderPearlEntity pearl = new EnderPearlEntity(context.getWorld(), player);
    final Vec3d start = Vec3d.ofCenter(rig.door().origin().north(2));
    pearl.setPosition(start);
    pearl.setVelocity(0.0, 0.0, 1.5);
    context.getWorld().spawnEntity(pearl);
    context.waitAndRun(
        20,
        () -> {
          context.assertTrue(pearl.isRemoved(), "The pearl should have landed");
          context.assertTrue(
              !rig.site().warded(player.getBlockPos()),
              "The pearl should not carry a player past the door");
          rig.assertSealed();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void chorusFruitNeverLandsInsideAWard(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity player = survivor(context, new BlockPos(4, 1, 3));
    for (int bite = 0; bite < 40; bite++) {
      final ItemStack fruit = new ItemStack(Items.CHORUS_FRUIT);
      Items.CHORUS_FRUIT.finishUsing(fruit, world, player);
      context.assertTrue(!rig.site().warded(player.getBlockPos()), "Chorus landed inside a ward");
      player.getItemCooldownManager().remove(Items.CHORUS_FRUIT);
      final Vec3d feet = Vec3d.ofBottomCenter(context.getAbsolutePos(new BlockPos(4, 1, 3)));
      player.requestTeleport(feet.x, feet.y, feet.z);
    }
    rig.assertSealed();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aHopperFindsNothingToTake(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerWorld world = context.getWorld();
    context.assertTrue(
        HopperBlockEntity.getInventoryAt(world, rig.door().origin()) == null,
        "The door should have no inventory");
    context.assertTrue(
        HopperBlockEntity.getInventoryAt(world, context.getAbsolutePos(VaultTestRig.SHELL)) == null,
        "A shell should have no inventory");
    rig.assertSealed();
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aHopperMinecartFindsNothingToTake(TestContext context) {
    final VaultTestRig rig = rig(context);
    final HopperMinecartEntity cart =
        context.spawnEntity(EntityType.HOPPER_MINECART, new BlockPos(6, 1, 3));
    context.waitAndRun(
        20,
        () -> {
          context.assertTrue(cart.isEmpty(), "The cart should stay empty");
          cart.discard();
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aDropperCannotPutAnythingIn(TestContext context) {
    final VaultTestRig rig = rig(context);
    final BlockPos dropper = new BlockPos(7, 1, 3);
    context.setBlockState(
        dropper, Blocks.DROPPER.getDefaultState().with(DispenserBlock.FACING, Direction.SOUTH));
    final DropperBlockEntity entity = (DropperBlockEntity) context.getBlockEntity(dropper);
    entity.setStack(0, new ItemStack(Items.COBBLESTONE, 1));
    context.putAndRemoveRedstoneBlock(dropper.north(), 2);
    context.waitAndRun(
        12,
        () -> {
          final long inWorld =
              context
                  .getWorld()
                  .getEntitiesByClass(
                      ItemEntity.class,
                      context.getTestBox().expand(4.0),
                      item -> item.getStack().isOf(Items.COBBLESTONE))
                  .size();
          context.assertTrue(
              entity.isEmpty() ? inWorld == 1 : inWorld == 0, "The item should not vanish");
          rig.assertSealed();
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aPlayerOutsideCannotOpenIt(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    rig.use(player);
    context.waitAndRun(
        6,
        () -> {
          rig.assertSealed();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void creativeIsNotBoundByTheSeal(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.OUTSIDE).player();
    player.changeGameMode(GameMode.CREATIVE);
    rig.use(player);
    context.waitAndRun(
        30,
        () -> {
          context.assertTrue(!rig.isShut(), "Creative should not be held by the seal");
          context.assertTrue(rig.lock().locked(), "Creative should leave the shared lock alone");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = SLOW)
  public void aCreativeVisitLeavesTheDoorShutForEveryoneElse(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity visitor =
        ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.OUTSIDE).player();
    visitor.changeGameMode(GameMode.CREATIVE);
    rig.use(visitor);
    ConnectedTestPlayer.leaveWithoutFinishing(context, visitor);
    final ServerPlayerEntity survivor = survivor(context, VaultTestRig.OUTSIDE);
    context.waitAndRun(
        30,
        () -> {
          rig.assertSealed();
          rig.finish(survivor);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void anUnlockedSealedDoorOpensByUse(TestContext context) {
    final VaultTestRig rig = rig(context);
    DoorLocks.put(context.getWorld(), rig.door().origin(), rig.lock().toggled());
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    rig.use(player);
    context.waitAndRun(
        4,
        () -> {
          context.assertTrue(!rig.isShut(), "An unlocked sealed door should open by use");
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void aNetheriteDoorCanNeverBePicked(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    player.setSneaking(true);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    rig.use(player);
    context.assertTrue(
        !PickAttempts.shared().isPickingAt(player.getUuid(), rig.door().origin())
            && !PuzzleAttempts.shared().isPickingAt(player.getUuid(), rig.door().origin()),
        "Netherite must not start a pick");
    rig.assertSealed();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-seal-config", tickLimit = FAST)
  public void lockSettingsDoNotChangeASealedDoor(TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    player.setSneaking(true);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(LockItems.lockpick()));
    TestSettings.of(LockConfig.LOCKS_ENABLED, false)
        .and(LockConfig.LOCKPICKING_ENABLED, false)
        .during(
            context,
            () -> {
              rig.use(player);
              context.assertTrue(
                  PickAttempts.shared().isPickingAt(player.getUuid(), rig.door().origin())
                      || PuzzleAttempts.shared().isPickingAt(player.getUuid(), rig.door().origin()),
                  "A pick should start with picking turned off");
              PickAttempts.shared().clear();
              PuzzleAttempts.shared().close(player.getUuid());
              player.closeHandledScreen();
              player.setSneaking(false);
              player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
              rig.use(player);
            });
    context.waitAndRun(
        4,
        () -> {
          rig.assertSealed();
          rig.finish(player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = SLOW)
  public void reArmingShutsAndLocksTheDoor(TestContext context) {
    final VaultTestRig rig = rig(context);
    DoorLocks.put(context.getWorld(), rig.door().origin(), rig.lock().toggled());
    final ServerPlayerEntity player = survivor(context, VaultTestRig.OUTSIDE);
    rig.use(player);
    context.waitAndRun(
        30,
        () -> {
          context.assertTrue(!rig.isShut(), "The door should be open first");
          SealedDoorKeeper.relock(context.getWorld(), rig.site());
          context.waitAndRun(
              30,
              () -> {
                rig.assertSealed();
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = FAST)
  public void theArmedEventRelocks(TestContext context) {
    final VaultTestRig rig = rig(context);
    DoorLocks.put(context.getWorld(), rig.door().origin(), rig.lock().toggled());
    VaultEvents.ARMED.invoker().onSiteChanged(context.getWorld(), rig.site());
    context.assertTrue(rig.lock().locked(), "ARMED should lock the door again");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "vault-seal-rearm", tickLimit = SLOW)
  public void aReArmWaitsForThePlayerToGoAway(TestContext context) {
    final VaultTestRig rig = rig(context);
    DoorLocks.put(context.getWorld(), rig.door().origin(), rig.lock().toggled());
    VaultSites.of(context.getWorld())
        .updateRun(
            rig.site().key(), run -> run.withClocksStarted(List.of(), Set.of(), 0L, LONG_AGO));
    final ServerPlayerEntity player = survivor(context, VaultTestRig.INSIDE);
    context.waitAndRun(
        30,
        () -> {
          context.assertTrue(!rig.lock().locked(), "A vault with a player inside should not lock");
          player.setPosition(Vec3d.ofBottomCenter(context.getAbsolutePos(OUT_OF_REACH)));
          context.waitAndRun(
              30,
              () -> {
                context.assertTrue(
                    rig.lock().locked(), "A vault with nobody near should lock again");
                rig.finish(player);
              });
        });
  }
}
