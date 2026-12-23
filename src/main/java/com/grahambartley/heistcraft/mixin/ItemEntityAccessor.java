package com.grahambartley.heistcraft.mixin;

import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemEntity.class)
public interface ItemEntityAccessor {

  @Accessor("throwerUuid")
  UUID heistCraft$throwerUuid();

  @Accessor("throwerUuid")
  void heistCraft$setThrowerUuid(UUID thrower);

  @Accessor("owner")
  UUID heistCraft$pickupOwner();
}
