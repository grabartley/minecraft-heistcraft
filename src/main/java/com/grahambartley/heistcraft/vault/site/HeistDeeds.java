package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record HeistDeeds(
    Set<BlockPos> boxes,
    Set<Identifier> uniques,
    int emeralds,
    boolean loud,
    boolean disguised,
    int downs,
    int deaths,
    int skillExperience,
    boolean openedDepositBox,
    boolean coverBlown) {

  public static final HeistDeeds NONE =
      new HeistDeeds(Set.of(), Set.of(), 0, false, false, 0, 0, 0, false, false);

  public static final Codec<HeistDeeds> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      setOf(BlockPos.CODEC).fieldOf("boxes").forGetter(HeistDeeds::boxes),
                      setOf(Identifier.CODEC).fieldOf("uniques").forGetter(HeistDeeds::uniques),
                      Codec.INT.fieldOf("emeralds").forGetter(HeistDeeds::emeralds),
                      Codec.BOOL.fieldOf("loud").forGetter(HeistDeeds::loud),
                      Codec.BOOL.fieldOf("disguised").forGetter(HeistDeeds::disguised),
                      Codec.INT.fieldOf("downs").forGetter(HeistDeeds::downs),
                      Codec.INT.fieldOf("deaths").forGetter(HeistDeeds::deaths),
                      Codec.INT
                          .optionalFieldOf("skill_experience", 0)
                          .forGetter(HeistDeeds::skillExperience),
                      Codec.BOOL
                          .optionalFieldOf("opened_deposit_box", false)
                          .forGetter(HeistDeeds::openedDepositBox),
                      Codec.BOOL
                          .optionalFieldOf("cover_blown", false)
                          .forGetter(HeistDeeds::coverBlown))
                  .apply(instance, HeistDeeds::new));

  public HeistDeeds {
    boxes = Set.copyOf(boxes);
    uniques = Set.copyOf(uniques);
  }

  public boolean unhurt() {
    return downs == 0 && deaths == 0;
  }

  public HeistDeeds withBox(final BlockPos box) {
    return new HeistDeeds(
        joined(boxes, Set.of(box.toImmutable())),
        uniques,
        emeralds,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withUniques(final Collection<Identifier> found) {
    return new HeistDeeds(
        boxes,
        joined(uniques, found),
        emeralds,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withEmeralds(final int more) {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds + more,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withEmeraldsSettled() {
    return new HeistDeeds(
        boxes,
        uniques,
        0,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds asLoud() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        true,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds asDisguised() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        true,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withoutApproach() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        false,
        false,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withDown() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        disguised,
        downs + 1,
        deaths,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withDeath() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        disguised,
        downs,
        deaths + 1,
        skillExperience,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withSkillExperience(final int paid) {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        disguised,
        downs,
        deaths,
        paid,
        openedDepositBox,
        coverBlown);
  }

  public HeistDeeds withDepositBoxOpened() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        true,
        coverBlown);
  }

  public HeistDeeds withCoverBlown() {
    return new HeistDeeds(
        boxes,
        uniques,
        emeralds,
        loud,
        disguised,
        downs,
        deaths,
        skillExperience,
        openedDepositBox,
        true);
  }

  private static <T> Set<T> joined(final Set<T> set, final Collection<T> more) {
    final Set<T> grown = new HashSet<>(set);
    grown.addAll(more);
    return grown;
  }

  private static <T> Codec<Set<T>> setOf(final Codec<T> codec) {
    return codec.listOf().xmap(Set::copyOf, List::copyOf);
  }
}
