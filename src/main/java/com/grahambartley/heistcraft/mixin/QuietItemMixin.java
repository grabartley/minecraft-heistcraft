package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stealth.Hush;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public class QuietItemMixin {

  @Inject(method = "occludeVibrationSignals", at = @At("HEAD"), cancellable = true)
  private void heistcraft$landUnheard(final CallbackInfoReturnable<Boolean> cir) {
    if (Hush.shakesNothing((ItemEntity) (Object) this)) {
      cir.setReturnValue(true);
    }
  }
}
