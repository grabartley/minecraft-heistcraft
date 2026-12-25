package com.grahambartley.heistcraft.vault.enemy;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.util.math.BlockPos;

record ShiftHalves(List<BlockPos> smaller, List<BlockPos> larger) {

  static ShiftHalves of(final Collection<BlockPos> posts, final long seed) {
    final List<BlockPos> shuffled = new ArrayList<>(posts.stream().distinct().sorted().toList());
    Collections.shuffle(shuffled, new Random(seed));
    final int middle = shuffled.size() / 2;
    return new ShiftHalves(
        List.copyOf(shuffled.subList(0, middle)),
        List.copyOf(shuffled.subList(middle, shuffled.size())));
  }

  List<BlockPos> leavingAfter(final int changes) {
    return changes % 2 == 0 ? smaller : larger;
  }
}
