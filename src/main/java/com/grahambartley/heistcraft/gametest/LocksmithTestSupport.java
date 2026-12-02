package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.MerchantScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class LocksmithTestSupport {

  public static final int OUTPUT_SLOT = 2;
  public static final int LEFT_BUTTON = 0;

  private LocksmithTestSupport() {}

  public static VillagerEntity locksmith(
      final TestContext context, final BlockPos where, final int level) {
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, where);
    villager.setAiDisabled(true);
    villager.setVillagerData(
        villager.getVillagerData().withProfession(Locksmiths.profession()).withLevel(level));
    return villager;
  }

  public static MerchantScreenHandler trade(
      final ServerPlayerEntity player, final VillagerEntity villager) {
    villager.interactMob(player, Hand.MAIN_HAND);
    if (player.currentScreenHandler instanceof MerchantScreenHandler handler) {
      return handler;
    }
    throw new IllegalStateException("The locksmith should have opened a trade");
  }

  public static void choose(final MerchantScreenHandler handler, final Predicate<ItemStack> sold) {
    for (int row = 0; row < handler.getRecipes().size(); row++) {
      if (sold.test(handler.getRecipes().get(row).getSellItem())) {
        handler.setRecipeIndex(row);
        handler.switchTo(row);
        return;
      }
    }
    throw new IllegalStateException("The locksmith does not sell that");
  }

  public static void shiftClickTheResult(
      final MerchantScreenHandler handler, final ServerPlayerEntity player) {
    handler.onSlotClick(OUTPUT_SLOT, LEFT_BUTTON, SlotActionType.QUICK_MOVE, player);
  }

  public static void clickTheResult(
      final MerchantScreenHandler handler, final ServerPlayerEntity player) {
    handler.onSlotClick(OUTPUT_SLOT, LEFT_BUTTON, SlotActionType.PICKUP, player);
  }

  public static void giveEmeralds(final ServerPlayerEntity player, final int count) {
    player.getInventory().insertStack(new ItemStack(Items.EMERALD, count));
  }

  public static int carried(final ServerPlayerEntity player, final Item item) {
    return player.getInventory().count(item)
        + (player.currentScreenHandler.getCursorStack().isOf(item)
            ? player.currentScreenHandler.getCursorStack().getCount()
            : 0);
  }

  public static void withLocksmithConfig(
      final UnaryOperator<LocksmithConfig> change, final Runnable body) {
    final ServerConfigService service = service();
    final var original = service.get();
    try {
      service.update(original.withLocksmith(change.apply(original.locksmith())));
      body.run();
    } finally {
      service.update(original);
    }
  }

  public static void applyLocksmithConfig(final UnaryOperator<LocksmithConfig> change) {
    final ServerConfigService service = service();
    service.update(service.get().withLocksmith(change.apply(service.get().locksmith())));
  }

  private static ServerConfigService service() {
    return ServerConfigHolder.service()
        .orElseThrow(
            () -> new IllegalStateException("A started server should have a config service"));
  }
}
