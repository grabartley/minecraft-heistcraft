package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.body.BodyHandling;
import com.grahambartley.heistcraft.client.downed.ReviveHold;
import com.grahambartley.heistcraft.client.pocket.PocketHold;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class BodyUseMixin {

  @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
  private void heistcraft$handleBodies(final CallbackInfo ci) {
    final MinecraftClient client = (MinecraftClient) (Object) this;
    if (PocketHold.takesUse(client)
        || BodyHandling.takesUse(client)
        || ReviveHold.takesUse(client)) {
      ci.cancel();
    }
  }
}
