package com.grahambartley.heistcraft.skill;

import com.grahambartley.shared.skills.api.SkillData;
import java.util.function.ToIntFunction;
import net.minecraft.util.Identifier;

public final class TreeMastery {

  private TreeMastery() {}

  public static boolean mastered(
      final SkillData data, final Identifier tree, final ToIntFunction<Identifier> rank) {
    return data.skills().entrySet().stream()
        .filter(
            entry ->
                data.branchOf(entry.getValue())
                    .filter(branch -> branch.tree().equals(tree))
                    .isPresent())
        .allMatch(entry -> rank.applyAsInt(entry.getKey()) >= entry.getValue().maxRank());
  }
}
