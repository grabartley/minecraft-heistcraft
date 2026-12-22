package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.loot.BoxScreenSize;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.DepositBoxScreenHandler;
import com.grahambartley.heistcraft.vault.loot.DepositBoxes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

final class VaultLootSupport {

  private VaultLootSupport() {}

  static DepositBoxBlockEntity place(
      final TestContext context, final BlockPos relative, final DepositBoxKind kind) {
    context.setBlockState(
        relative, DepositBoxes.block().getDefaultState().with(DepositBoxBlock.KIND, kind));
    return box(context, relative);
  }

  static DepositBoxBlockEntity box(final TestContext context, final BlockPos relative) {
    return (DepositBoxBlockEntity)
        context.getWorld().getBlockEntity(context.getAbsolutePos(relative));
  }

  static void use(
      final TestContext context, final ServerPlayerEntity player, final BlockPos relative) {
    final BlockPos pos = context.getAbsolutePos(relative);
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false));
  }

  static boolean isViewing(final ServerPlayerEntity player) {
    return player.currentScreenHandler instanceof DepositBoxScreenHandler;
  }

  static List<ItemStack> shown(final ServerPlayerEntity player) {
    final DepositBoxScreenHandler handler = (DepositBoxScreenHandler) player.currentScreenHandler;
    final List<ItemStack> stacks = new ArrayList<>();
    for (int slot = 0; slot < handler.getRows() * BoxScreenSize.SLOTS_PER_ROW; slot++) {
      if (!handler.getSlot(slot).getStack().isEmpty()) {
        stacks.add(handler.getSlot(slot).getStack().copy());
      }
    }
    return stacks;
  }

  static void takeEverything(final ServerPlayerEntity player) {
    final DepositBoxScreenHandler handler = (DepositBoxScreenHandler) player.currentScreenHandler;
    final int slots = handler.getRows() * BoxScreenSize.SLOTS_PER_ROW;
    boolean took = true;
    while (took) {
      took = false;
      for (int slot = 0; slot < slots; slot++) {
        if (!handler.getSlot(slot).getStack().isEmpty()) {
          handler.onSlotClick(slot, 0, SlotActionType.QUICK_MOVE, player);
          took = true;
        }
      }
    }
  }

  static void takeOne(final ServerPlayerEntity player) {
    final DepositBoxScreenHandler handler = (DepositBoxScreenHandler) player.currentScreenHandler;
    handler.onSlotClick(0, 0, SlotActionType.QUICK_MOVE, player);
  }

  static int total(final List<ItemStack> stacks) {
    return stacks.stream().mapToInt(ItemStack::getCount).sum();
  }

  static int carried(final ServerPlayerEntity player) {
    int count = 0;
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      count += player.getInventory().getStack(slot).getCount();
    }
    return count;
  }

  static void withVaults(final UnaryOperator<VaultConfig> change, final Runnable body) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    service.update(original.withVaults(change.apply(original.vaults())));
    try {
      body.run();
    } finally {
      service.update(original);
    }
  }

  static void withVaultsAndNoFence(final UnaryOperator<VaultConfig> change, final Runnable body) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig original = service.get();
    service.update(original.withFence(original.fence().withFenceEnabled(false)));
    try {
      withVaults(change, body);
    } finally {
      service.update(original);
    }
  }
}
