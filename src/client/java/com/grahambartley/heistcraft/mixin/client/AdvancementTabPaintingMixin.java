package com.grahambartley.heistcraft.mixin.client;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.client.gui.PaintingScroll;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.advancement.AdvancementTab;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AdvancementTab.class)
public abstract class AdvancementTabPaintingMixin {

  @Unique
  private static final Identifier HEISTCRAFT_PAINTING =
      Identifier.of(
          HeistCraft.MOD_ID, "textures/gui/advancements/backgrounds/locksmith_blueprint.png");

  @Shadow private double originX;
  @Shadow private double originY;

  @WrapOperation(
      method = "render",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIFFIIII)V"))
  private void heistCraft$drawThePaintingOneToOne(
      final DrawContext context,
      final Identifier texture,
      final int x,
      final int y,
      final float u,
      final float v,
      final int width,
      final int height,
      final int textureWidth,
      final int textureHeight,
      final Operation<Void> original) {
    if (!HEISTCRAFT_PAINTING.equals(texture)) {
      original.call(context, texture, x, y, u, v, width, height, textureWidth, textureHeight);
      return;
    }
    original.call(
        context,
        texture,
        x,
        y,
        (float) PaintingScroll.u(x, MathHelper.floor(originX)),
        (float) PaintingScroll.v(y, MathHelper.floor(originY)),
        width,
        height,
        PaintingScroll.WIDTH,
        PaintingScroll.HEIGHT);
  }
}
