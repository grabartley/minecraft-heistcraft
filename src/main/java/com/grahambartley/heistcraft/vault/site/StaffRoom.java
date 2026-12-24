package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public record StaffRoom(BlockBox box, BitSet cells) {

  private static final Codec<BitSet> CELLS =
      Codec.LONG_STREAM.xmap(
          words -> BitSet.valueOf(words.toArray()), cells -> Arrays.stream(cells.toLongArray()));

  public static final Codec<StaffRoom> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BlockBox.CODEC.fieldOf("box").forGetter(StaffRoom::box),
                      CELLS.fieldOf("cells").forGetter(StaffRoom::cells))
                  .apply(instance, StaffRoom::new));

  public StaffRoom {
    cells = (BitSet) cells.clone();
  }

  @Override
  public BitSet cells() {
    return (BitSet) cells.clone();
  }

  public static StaffRoom of(final Collection<BlockPos> space) {
    final BlockBox box =
        BlockBox.encompassPositions(space)
            .orElseThrow(() -> new IllegalArgumentException("A room needs some space"));
    final BitSet cells = new BitSet();
    space.forEach(pos -> cells.set(index(box, pos)));
    return new StaffRoom(box, cells);
  }

  public boolean contains(final BlockPos pos) {
    return box.contains(pos) && cells.get(index(box, pos));
  }

  private static int index(final BlockBox box, final BlockPos pos) {
    final int x = pos.getX() - box.getMinX();
    final int y = pos.getY() - box.getMinY();
    final int z = pos.getZ() - box.getMinZ();
    return (y * box.getBlockCountZ() + z) * box.getBlockCountX() + x;
  }
}
