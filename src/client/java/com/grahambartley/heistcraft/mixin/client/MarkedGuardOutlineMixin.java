package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.plan.MarkedGuards;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MinecraftClient.class)
public abstract class MarkedGuardOutlineMixin {

  @ModifyReturnValue(method = "hasOutline", at = @At("RETURN"))
  private boolean heistCraftMarkedGuardOutline(final boolean original, final Entity entity) {
    return original || MarkedGuards.isMarked(entity);
  }
}
