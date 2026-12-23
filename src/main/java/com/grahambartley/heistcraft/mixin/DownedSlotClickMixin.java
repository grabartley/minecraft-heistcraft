package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.downed.Downed;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenHandler.class)
public abstract class DownedSlotClickMixin {

  @Inject(method = "onSlotClick", at = @At("HEAD"), cancellable = true)
  private void heistcraft$moveNothingWhileDowned(
      final int slot,
      final int button,
      final SlotActionType action,
      final PlayerEntity player,
      final CallbackInfo ci) {
    if (Downed.isDown(player)) {
      ci.cancel();
    }
  }
}
