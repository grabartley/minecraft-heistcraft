package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.loot.BoxScreenSize;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.DepositBoxScreenHandler;
import com.grahambartley.heistcraft.vault.loot.DepositBoxes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class VaultLootSupport {

  private static final int BAGS = 2;

  private VaultLootSupport() {}

  public static ItemStack bagOf(final ItemStack... loot) {
    final ItemStack bag = new ItemStack(LootBags.item());
    bag.set(DataComponentTypes.BUNDLE_CONTENTS, new BundleContentsComponent(List.of(loot)));
    return bag;
  }

  public static DepositBoxBlockEntity place(
      final TestContext context, final BlockPos relative, final DepositBoxKind kind) {
    context.setBlockState(
        relative, DepositBoxes.block().getDefaultState().with(DepositBoxBlock.KIND, kind));
    return box(context, relative);
  }

  static DepositBoxBlockEntity box(final TestContext context, final BlockPos relative) {
    return (DepositBoxBlockEntity)
        context.getWorld().getBlockEntity(context.getAbsolutePos(relative));
  }

  public static void use(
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

  public static void takeEverything(final ServerPlayerEntity player) {
    carryBags(player);
    final DepositBoxScreenHandler handler = (DepositBoxScreenHandler) player.currentScreenHandler;
    final int slots = handler.getRows() * BoxScreenSize.SLOTS_PER_ROW;
    int before;
    do {
      before = carried(player);
      for (int slot = 0; slot < slots; slot++) {
        click(player, slot);
      }
    } while (carried(player) > before);
  }

  static void click(final ServerPlayerEntity player, final int slot) {
    player.currentScreenHandler.onSlotClick(slot, 0, SlotActionType.QUICK_MOVE, player);
  }

  private static void carryBags(final ServerPlayerEntity player) {
    if (LootBags.carriedBy(player).findAny().isEmpty()) {
      final PlayerInventory inventory = player.getInventory();
      for (int slot = inventory.main.size() - BAGS; slot < inventory.main.size(); slot++) {
        inventory.setStack(slot, new ItemStack(LootBags.item()));
      }
    }
  }

  static void takeOne(final ServerPlayerEntity player) {
    carryBags(player);
    click(player, 0);
  }

  static int total(final List<ItemStack> stacks) {
    return stacks.stream().mapToInt(ItemStack::getCount).sum();
  }

  static int carried(final ServerPlayerEntity player) {
    int count = 0;
    for (int slot = 0; slot < player.getInventory().size(); slot++) {
      final ItemStack stack = player.getInventory().getStack(slot);
      count += LootBags.isBag(stack) ? total(ItemStore.contents(stack)) : stack.getCount();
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

  static VaultSite inRun(final VaultSite site, final RegistryKey<VaultType> type, final int run) {
    return keyed(site.key(), site, type, run);
  }

  static VaultSite keyed(
      final long key, final VaultSite site, final RegistryKey<VaultType> type, final int run) {
    return new VaultSite(
        key,
        type,
        site.bounds(),
        site.wards(),
        site.entrance(),
        site.fixtures(),
        site.run(),
        site.shift(),
        run,
        site.rooms(),
        site.sockets(),
        site.staffRooms());
  }
}
