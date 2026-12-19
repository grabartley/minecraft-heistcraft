package com.grahambartley.heistcraft.mixin;

import com.mojang.datafixers.util.Either;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.processor.StructureProcessorList;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SinglePoolElement.class)
public interface SinglePoolElementAccessor {

  @Accessor("location")
  Either<Identifier, StructureTemplate> heistCraft$location();

  @Accessor("processors")
  RegistryEntry<StructureProcessorList> heistCraft$processors();
}
