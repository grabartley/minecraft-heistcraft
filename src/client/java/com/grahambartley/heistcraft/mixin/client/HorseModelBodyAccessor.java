package com.grahambartley.heistcraft.mixin.client;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.HorseEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(HorseEntityModel.class)
public interface HorseModelBodyAccessor {

  @Accessor("body")
  ModelPart heistCraft$body();
}
