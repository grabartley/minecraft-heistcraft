package com.grahambartley.heistcraft.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;

public final class DoorCodecs {

  private DoorCodecs() {}

  public static <T extends DoorBlock> MapCodec<T> of(
      final RecordCodecBuilder<T, AbstractBlock.Settings> settings,
      final BiFunction<BlockSetType, AbstractBlock.Settings, T> door) {
    return RecordCodecBuilder.mapCodec(
        instance ->
            instance
                .group(
                    BlockSetType.CODEC
                        .fieldOf("block_set_type")
                        .forGetter(DoorBlock::getBlockSetType),
                    settings)
                .apply(instance, door));
  }
}
