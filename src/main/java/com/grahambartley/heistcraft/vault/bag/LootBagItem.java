package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.item.Throws;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.List;
import java.util.Optional;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class LootBagItem extends Item {

  public static final String WEIGHT_KEY = "heistcraft.loot_bag.weight";
  private static final float THROW_PITCH = 0.6f;

  public LootBagItem(final Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    Throws.launch(
        world,
        user,
        stack,
        LootBagEntity.SPEED,
        0.0f,
        Throws.toss(THROW_PITCH),
        one -> LootBagEntity.thrown(world, user, one));
    return TypedActionResult.success(stack, world.isClient());
  }

  @Override
  public boolean canBeNested() {
    return false;
  }

  @Override
  public boolean onStackClicked(
      final ItemStack bag, final Slot slot, final ClickType click, final PlayerEntity player) {
    return click == ClickType.RIGHT && !slot.hasStack() && HeavyLoot.keepsIn(bag, player)
        || store(player).clickOnSlot(bag, slot, click, player);
  }

  @Override
  public boolean onClicked(
      final ItemStack bag,
      final ItemStack cursor,
      final Slot slot,
      final ClickType click,
      final PlayerEntity player,
      final StackReference cursorReference) {
    return click == ClickType.RIGHT && cursor.isEmpty() && HeavyLoot.keepsIn(bag, player)
        || store(player).clickWithCursor(bag, cursor, slot, click, player, cursorReference);
  }

  private static ItemStore store(final PlayerEntity player) {
    return LootBags.store(player.getWorld().getRegistryManager());
  }

  @Override
  public Optional<TooltipData> getTooltipData(final ItemStack bag) {
    return ItemStore.tooltip(bag);
  }

  @Override
  public void appendTooltip(
      final ItemStack bag,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    final RegistryWrapper.WrapperLookup registries = context.getRegistryLookup();
    if (registries != null) {
      tooltip.add(
          Text.translatable(WEIGHT_KEY, LootWeights.inBag(registries, bag), BagLoad.CAPACITY)
              .formatted(Formatting.GRAY));
    }
  }

  @Override
  public void onItemEntityDestroyed(final ItemEntity entity) {
    ItemStore.spill(entity);
  }
}
