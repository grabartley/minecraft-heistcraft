package com.grahambartley.heistcraft.mixin;

import java.util.UUID;
import net.minecraft.entity.projectile.ProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ProjectileEntity.class)
public interface ProjectileOwnerAccessor {

  @Accessor("ownerUuid")
  UUID heistCraft$ownerUuid();
}
