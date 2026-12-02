package com.grahambartley.heistcraft.vault.relic;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.locksmith.LocksmithBenchBlock;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;

public final class SealItem extends Item {

  private static final String TOO_FEW_KEY = "heistcraft.seal.too_few";

  public SealItem(final Settings settings) {
    super(settings);
  }

  @Override
  public ActionResult useOnBlock(final ItemUsageContext context) {
    final PlayerEntity player = context.getPlayer();
    if (player == null
        || !(context.getWorld().getBlockState(context.getBlockPos()).getBlock()
            instanceof LocksmithBenchBlock)) {
      return ActionResult.PASS;
    }
    if (!context.getWorld().isClient()) {
      forge(player);
    }
    return ActionResult.success(context.getWorld().isClient());
  }

  private static void forge(final PlayerEntity player) {
    final int required = ServerConfigHolder.current().vaults().sealsRequired();
    final PlayerInventory inventory = player.getInventory();
    final int carried = inventory.count(VaultItems.seal());
    if (carried < required) {
      player.sendMessage(Text.translatable(TOO_FEW_KEY, carried, required), true);
      return;
    }
    inventory.remove(stack -> stack.isOf(VaultItems.seal()), required, inventory);
    inventory.offerOrDrop(new ItemStack(VaultItems.sovereignKey()));
  }
}
