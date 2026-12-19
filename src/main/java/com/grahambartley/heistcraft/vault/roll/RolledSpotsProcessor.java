package com.grahambartley.heistcraft.vault.roll;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.processor.StructureProcessor;
import net.minecraft.structure.processor.StructureProcessorType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public final class RolledSpotsProcessor extends StructureProcessor {

  public static final MapCodec<RolledSpotsProcessor> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockPos.CODEC
                          .listOf()
                          .fieldOf("cleared")
                          .forGetter(RolledSpotsProcessor::cleared))
                  .apply(instance, RolledSpotsProcessor::new));

  private static StructureProcessorType<RolledSpotsProcessor> type;

  private final List<BlockPos> cleared;
  private final Set<BlockPos> lookup;

  public RolledSpotsProcessor(final List<BlockPos> cleared) {
    this.cleared = List.copyOf(cleared);
    this.lookup = new HashSet<>(this.cleared);
  }

  public static synchronized void register() {
    if (type == null) {
      type =
          Registry.register(
              Registries.STRUCTURE_PROCESSOR,
              Identifier.of(HeistCraft.MOD_ID, "rolled_spots"),
              () -> CODEC);
    }
  }

  public List<BlockPos> cleared() {
    return cleared;
  }

  @Override
  public StructureTemplate.StructureBlockInfo process(
      final WorldView world,
      final BlockPos pos,
      final BlockPos pivot,
      final StructureTemplate.StructureBlockInfo original,
      final StructureTemplate.StructureBlockInfo current,
      final StructurePlacementData data) {
    if (current == null || !lookup.contains(original.pos())) {
      return current;
    }
    return new StructureTemplate.StructureBlockInfo(
        current.pos(), Blocks.AIR.getDefaultState(), null);
  }

  @Override
  protected StructureProcessorType<?> getType() {
    return type;
  }
}
