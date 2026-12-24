package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.village.theft.ChestHandling;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public abstract class VillageChestBlastMixin {

  @Shadow @Final private World world;

  @Inject(method = "affectWorld", at = @At("HEAD"))
  private void heistCraft$noticeABlownUpChest(final boolean particles, final CallbackInfo info) {
    if (!world.isClient) {
      ChestHandling.blast(world, (Explosion) (Object) this);
    }
  }
}
