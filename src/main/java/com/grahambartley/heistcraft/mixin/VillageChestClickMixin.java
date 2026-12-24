package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.ChestHandling;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ScreenHandler.class)
public abstract class VillageChestClickMixin {

  @WrapMethod(method = "onSlotClick")
  private void heistCraft$noticeWhatIsTaken(
      final int slot,
      final int button,
      final SlotActionType action,
      final PlayerEntity player,
      final Operation<Void> original) {
    ChestHandling.click(
        (ScreenHandler) (Object) this, player, () -> original.call(slot, button, action, player));
  }
}
