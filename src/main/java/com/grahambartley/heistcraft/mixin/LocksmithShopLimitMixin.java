package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.locksmith.LocksmithShops;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.StructurePoolElement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.structure.pool.StructurePoolBasedGenerator$StructurePoolGenerator")
public abstract class LocksmithShopLimitMixin {

  @Shadow @Final private List<? super PoolStructurePiece> children;

  @ModifyExpressionValue(
      method = "generatePiece",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/structure/pool/StructurePool;getElementIndicesInRandomOrder(Lnet/minecraft/util/math/random/Random;)Ljava/util/List;"))
  private List<StructurePoolElement> heistCraft$atMostOneShop(
      final List<StructurePoolElement> elements) {
    return LocksmithShops.placeable(elements, children);
  }
}
