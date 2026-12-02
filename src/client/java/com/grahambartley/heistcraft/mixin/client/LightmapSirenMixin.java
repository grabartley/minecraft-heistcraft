package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.client.render.siren.SirenLightmap;
import com.grahambartley.heistcraft.client.render.siren.SirenTint;
import com.grahambartley.heistcraft.client.render.siren.VaultSiren;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightmapTextureManager.class)
abstract class LightmapSirenMixin implements SirenLightmap {

  @Shadow private boolean dirty;

  @Shadow
  public abstract void update(float tickDelta);

  @Override
  public void heistCraft$redraw(final float tickDelta) {
    dirty = true;
    update(tickDelta);
    dirty = true;
  }

  @WrapOperation(
      method = "update",
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/client/texture/NativeImage;setColor(III)V"))
  private void heistCraft$tintForTheSiren(
      final NativeImage image,
      final int blockLight,
      final int skyLight,
      final int color,
      final Operation<Void> original) {
    final MinecraftClient client = MinecraftClient.getInstance();
    final double strength =
        client.world == null ? 0.0 : VaultSiren.lightmapStrength(client.world.getTime());
    original.call(
        image,
        blockLight,
        skyLight,
        strength == 0.0 ? color : SirenTint.tinted(color, blockLight, strength));
  }
}
