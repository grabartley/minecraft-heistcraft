package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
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
    boolean coverBlown,
    boolean lastStood) {

  public static final HeistDeeds NONE =
      new HeistDeeds(Set.of(), Set.of(), 0, false, false, 0, 0, 0, false, false, false);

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
                          .forGetter(HeistDeeds::coverBlown),
                      Codec.BOOL
                          .optionalFieldOf("last_stood", false)
                          .forGetter(HeistDeeds::lastStood))
                  .apply(instance, HeistDeeds::new));

  public HeistDeeds {
    boxes = Set.copyOf(boxes);
    uniques = Set.copyOf(uniques);
  }

  public boolean unhurt() {
    return downs == 0 && deaths == 0;
  }

  public HeistDeeds withBox(final BlockPos box) {
    return edited(edit -> edit.boxes = joined(boxes, Set.of(box.toImmutable())));
  }

  public HeistDeeds withUniques(final Collection<Identifier> found) {
    return edited(edit -> edit.uniques = joined(uniques, found));
  }

  public HeistDeeds withEmeralds(final int more) {
    return edited(edit -> edit.emeralds += more);
  }

  public HeistDeeds withEmeraldsSettled() {
    return edited(edit -> edit.emeralds = 0);
  }

  public HeistDeeds asLoud() {
    return edited(edit -> edit.loud = true);
  }

  public HeistDeeds asDisguised() {
    return edited(edit -> edit.disguised = true);
  }

  public HeistDeeds withoutApproach() {
    return edited(
        edit -> {
          edit.loud = false;
          edit.disguised = false;
        });
  }

  public HeistDeeds withDown() {
    return edited(edit -> edit.downs++);
  }

  public HeistDeeds withDeath() {
    return edited(edit -> edit.deaths++);
  }

  public HeistDeeds withSkillExperience(final int paid) {
    return edited(edit -> edit.skillExperience = paid);
  }

  public HeistDeeds withDepositBoxOpened() {
    return edited(edit -> edit.openedDepositBox = true);
  }

  public HeistDeeds withCoverBlown() {
    return edited(edit -> edit.coverBlown = true);
  }

  public HeistDeeds withLastStand() {
    return edited(edit -> edit.lastStood = true);
  }

  private HeistDeeds edited(final Consumer<HeistDeedsEdit> change) {
    final HeistDeedsEdit edit = new HeistDeedsEdit(this);
    change.accept(edit);
    return edit.toDeeds();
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
