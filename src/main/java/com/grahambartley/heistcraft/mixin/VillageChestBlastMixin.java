package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.ChestHandling;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Explosion.class)
public abstract class VillageChestBlastMixin {

  @Shadow @Final private World world;
  @Shadow @Final private DamageSource damageSource;

  @WrapMethod(method = "affectWorld")
  private void heistCraft$noticeABlownUpChest(
      final boolean particles, final Operation<Void> original) {
    if (world.isClient) {
      original.call(particles);
      return;
    }
    ChestHandling.blast(
        world,
        damageSource,
        ((Explosion) (Object) this).getAffectedBlocks(),
        () -> original.call(particles));
  }
}
