package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.locksmith.LocksmithJobs;
import java.util.function.Predicate;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.poi.PointOfInterestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerProfession.class)
public abstract class LocksmithProfessionMixin {

  @Inject(method = "acquirableWorkstation", at = @At("RETURN"), cancellable = true)
  private void heistCraft$unemployedRespectTheSetting(
      final CallbackInfoReturnable<Predicate<RegistryEntry<PointOfInterestType>>> result) {
    if ((Object) this == VillagerProfession.NONE) {
      result.setReturnValue(LocksmithJobs.unemployedSeek(result.getReturnValue()));
    }
  }
}
