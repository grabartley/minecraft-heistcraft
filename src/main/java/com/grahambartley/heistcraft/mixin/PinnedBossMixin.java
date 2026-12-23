package com.grahambartley.heistcraft.mixin;

import com.grahambartley.heistcraft.stun.Pins;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Entity.class)
public class PinnedBossMixin {

  @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
  private Vec3d heistcraft$dragTheNet(final Vec3d movement, final MovementType type) {
    return type == MovementType.SELF ? Pins.slowed((Entity) (Object) this, movement) : movement;
  }
}
