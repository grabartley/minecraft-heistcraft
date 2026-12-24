package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

public record PlanSheet(
    BlockPos board,
    RegistryKey<VaultType> structure,
    boolean leading,
    boolean crewInside,
    boolean bonusAtStake,
    int bonusPercent,
    List<VaultWay> ways,
    List<Member> members,
    Optional<PlanChoices> committed) {

  public static final Codec<PlanSheet> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      BlockPos.CODEC.fieldOf("board").forGetter(PlanSheet::board),
                      VaultTypes.KEY_CODEC.fieldOf("structure").forGetter(PlanSheet::structure),
                      Codec.BOOL.fieldOf("leading").forGetter(PlanSheet::leading),
                      Codec.BOOL.fieldOf("crew_inside").forGetter(PlanSheet::crewInside),
                      Codec.BOOL.fieldOf("bonus_at_stake").forGetter(PlanSheet::bonusAtStake),
                      Codec.INT.fieldOf("bonus").forGetter(PlanSheet::bonusPercent),
                      VaultWay.CODEC.listOf().fieldOf("ways").forGetter(PlanSheet::ways),
                      Member.CODEC.listOf().fieldOf("members").forGetter(PlanSheet::members),
                      PlanChoices.CODEC
                          .optionalFieldOf("committed")
                          .forGetter(PlanSheet::committed))
                  .apply(instance, PlanSheet::new));

  public PlanSheet {
    ways = List.copyOf(ways);
    members = List.copyOf(members);
  }

  public boolean editable() {
    return leading && !crewInside;
  }

  public record Member(UUID id, String name) {

    public static final Codec<Member> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Uuids.CODEC.fieldOf("id").forGetter(Member::id),
                        Codec.STRING.fieldOf("name").forGetter(Member::name))
                    .apply(instance, Member::new));
  }
}
