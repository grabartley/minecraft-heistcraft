package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.LockConfig;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.KeyringContents;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class LockTestSupport {

  public static final String DOOR_TEMPLATE = "heistcraft:door_pad";
  public static final String FRAME_TEMPLATE = "heistcraft:frame_pad";
  public static final int TICK_LIMIT = 40;
  public static final BlockPos LOWER_HALF = new BlockPos(2, 1, 2);
  public static final String WIDE_DOOR_STYLE = "glass_door";
  public static final int WIDE_DOOR_SIZE = 3;

  public static final PickDurations FAST_PICKS = new PickDurations(2, 3, 4, 5);

  public static final UUID FIRST = UUID.fromString("11111111-2222-3333-4444-555555555555");
  public static final UUID SECOND = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  private LockTestSupport() {}

  public static ItemStack lock(final LockMetal metal, final UUID id) {
    final ItemStack stack = new ItemStack(LockItems.lock(metal));
    LockIdentity.stamp(stack, id);
    return stack;
  }

  public static ItemStack key(final LockMetal metal, final UUID id) {
    final ItemStack stack = new ItemStack(LockItems.key(metal));
    LockIdentity.stamp(stack, id);
    return stack;
  }

  public static int keysMatching(final PlayerEntity player, final UUID id) {
    return player.getInventory().main.stream()
        .filter(stack -> stack.getItem() instanceof KeyItem)
        .filter(stack -> LockIdentity.matches(stack, id))
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  public static void holdKeyFor(final PlayerEntity player, final UUID id) {
    final PlayerInventory inventory = player.getInventory();
    for (int slot = 0; slot < inventory.main.size(); slot++) {
      if (KeyAccess.grantsAccess(inventory.main.get(slot), id)) {
        final ItemStack key = inventory.removeStack(slot);
        player.setStackInHand(Hand.MAIN_HAND, key);
        return;
      }
    }
    throw new IllegalStateException("The player carries no key for " + id);
  }

  public static ItemStack keyring(final ItemStack... keys) {
    final ItemStack ring = new ItemStack(LockItems.keyring());
    KeyringContents contents = KeyringContents.EMPTY;
    for (final ItemStack key : keys) {
      contents = contents.with(key);
    }
    contents.applyTo(ring);
    return ring;
  }

  public static CraftingRecipeInput grid(final ItemStack... stacks) {
    return CraftingRecipeInput.create(stacks.length, 1, List.of(stacks));
  }

  public static BlockPos placeVanillaDoor(final TestContext context, final BlockPos lowerPos) {
    final var lower =
        Blocks.OAK_DOOR
            .getDefaultState()
            .with(DoorBlock.FACING, Direction.NORTH)
            .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
    context.setBlockState(lowerPos, lower);
    context.setBlockState(lowerPos.up(), lower.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    return lowerPos;
  }

  public static DoorLock fit(
      final TestContext context, final BlockPos relativePos, final boolean locked) {
    return fit(context, relativePos, LockMetal.IRON, locked);
  }

  public static DoorLock fit(
      final TestContext context,
      final BlockPos relativePos,
      final LockMetal metal,
      final boolean locked) {
    final ServerWorld world = context.getWorld();
    final BlockPos anchor = context.getAbsolutePos(relativePos);
    final DoorLock lock = new DoorLock(FIRST, metal, locked);
    DoorLocks.put(world, anchor, lock);
    return lock;
  }

  public static void applyLockConfig(final UnaryOperator<LockConfig> change) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    service.update(service.get().withLocks(change.apply(service.get().locks())));
  }

  public static DoorStructure wideDoor(final TestContext context) {
    final BlockPos origin =
        DoorTestSupport.buildWall(context, Direction.NORTH, WIDE_DOOR_SIZE, WIDE_DOOR_SIZE);
    final BaseDoorBlock door = DoorTestSupport.multiBlockDoorNamed(WIDE_DOOR_STYLE);
    return DoorStructurePlacer.place(
            context.getWorld(),
            door,
            new Opening(
                context.getAbsolutePos(origin), Direction.NORTH, WIDE_DOOR_SIZE, WIDE_DOOR_SIZE),
            false)
        .orElseThrow(() -> new IllegalStateException("The wide door should have been placed"));
  }

  public static void withLockConfig(final UnaryOperator<LockConfig> change, final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final HeistCraftConfig original = service.get();
    try {
      service.update(original.withLocks(change.apply(original.locks())));
      body.run();
    } finally {
      service.update(original);
    }
  }
}
