package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.ServerConfigService;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.KeyringContents;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class LockTestSupport {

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
    final ServerWorld world = context.getWorld();
    final BlockPos anchor = context.getAbsolutePos(relativePos);
    final DoorLock lock = new DoorLock(FIRST, LockMetal.IRON, locked);
    DoorLocks.put(world, anchor, lock);
    return lock;
  }

  public static void withLockConfig(final UnaryOperator<LockConfig> change, final Runnable body) {
    final ServerConfigService service =
        ServerConfigHolder.service()
            .orElseThrow(
                () -> new IllegalStateException("A started server should have a config service"));
    final MoreDoorsConfig original = service.get();
    try {
      service.update(original.withLocks(change.apply(original.locks())));
      body.run();
    } finally {
      service.update(original);
    }
  }
}
