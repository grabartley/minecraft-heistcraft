package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.VillageChests;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.LootableInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LootableInventory.class)
public interface VillageLootMixin {

  @Inject(method = "generateLoot", at = @At("HEAD"))
  private void heistCraft$rememberTheVillagesChest(
      final PlayerEntity player, final CallbackInfo info) {
    VillageChests.lootRolled((LootableInventory) this);
  }
}
