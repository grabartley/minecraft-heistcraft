package com.grahambartley.moredoors.mixin;

import com.grahambartley.moredoors.fence.Hideouts;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.StructurePoolElement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.structure.pool.StructurePoolBasedGenerator$StructurePoolGenerator")
public abstract class HideoutLimitMixin {

  @Shadow @Final private List<? super PoolStructurePiece> children;

  @ModifyExpressionValue(
      method = "generatePiece",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/structure/pool/StructurePool;getElementIndicesInRandomOrder(Lnet/minecraft/util/math/random/Random;)Ljava/util/List;"))
  private List<StructurePoolElement> moreDoors$hideoutWhenRolled(
      final List<StructurePoolElement> elements) {
    return Hideouts.placeable(elements, children);
  }
}
