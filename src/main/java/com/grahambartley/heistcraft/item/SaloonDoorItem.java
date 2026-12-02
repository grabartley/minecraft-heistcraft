package com.grahambartley.heistcraft.item;

import com.grahambartley.heistcraft.advancement.DoorMilestone;
import com.grahambartley.heistcraft.advancement.ModCriteria;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TallBlockItem;
import net.minecraft.world.World;

public class SaloonDoorItem extends TallBlockItem {

  public SaloonDoorItem(final Block block, final Settings settings) {
    super(block, settings);
  }

  @Override
  public void onCraftByPlayer(final ItemStack stack, final World world, final PlayerEntity player) {
    super.onCraftByPlayer(stack, world, player);
    ModCriteria.MILESTONE.trigger(player, DoorMilestone.DOOR_CRAFTED);
  }
}
