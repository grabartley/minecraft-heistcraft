package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.ChestVisit;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenHandler.class)
public abstract class VillageChestClickMixin {

  @Unique private ChestVisit heistCraft$visit;

  @WrapMethod(method = "onSlotClick")
  private void heistCraft$noticeWhatIsTaken(
      final int slot,
      final int button,
      final SlotActionType action,
      final PlayerEntity player,
      final Operation<Void> original) {
    if (!(player instanceof ServerPlayerEntity thief)) {
      original.call(slot, button, action, player);
      return;
    }
    final ScreenHandler screen = (ScreenHandler) (Object) this;
    if (heistCraft$visit == null) {
      heistCraft$visit = ChestVisit.to(screen);
    }
    heistCraft$visit.click(thief, screen, () -> original.call(slot, button, action, player));
  }

  @Inject(method = "onClosed", at = @At("HEAD"))
  private void heistCraft$noticeWhatIsCarriedOff(
      final PlayerEntity player, final CallbackInfo info) {
    if (heistCraft$visit != null && player instanceof ServerPlayerEntity thief) {
      heistCraft$visit.leave(thief);
      heistCraft$visit = null;
    }
  }
}
