package com.grahambartley.heistcraft.client.skill;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.client.gui.blueprint.BlueprintInk;
import com.grahambartley.heistcraft.client.gui.wanted.WantedHud;
import com.grahambartley.shared.guns.client.api.GunHud;
import com.grahambartley.shared.skills.client.api.PowerBarLook;
import com.grahambartley.shared.skills.client.api.PowerBarPlace;
import com.grahambartley.shared.skills.client.api.SkillBackdrop;
import com.grahambartley.shared.skills.client.api.SkillLineStyle;
import com.grahambartley.shared.skills.client.api.SkillStroke;
import com.grahambartley.shared.skills.client.api.SkillTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

final class SkillBlueprint {

  private static final int WARM_CHALK = 0xFFFFE9A8;
  private static final int GREEN_CHALK = 0xFFA8F0B0;
  private static final int RED_CHALK = 0xFFFFA8A0;
  private static final int INK = 0xFF0B2A5C;
  private static final int SHADE = 0xC00B2A5C;
  private static final int LAMPLIGHT = 0x50000000;
  private static final int BENCH_SHADOW = 0xA0000000;
  private static final int FRAME = 24;
  private static final int STROKE = 2;
  private static final int PLANK = 16;
  private static final SkillBackdrop PLANKS =
      SkillBackdrop.tiled(Identifier.ofVanilla("textures/block/spruce_planks.png"), PLANK, PLANK);

  private SkillBlueprint() {}

  static SkillTheme theme() {
    return SkillTheme.builder()
        .backdrop(SkillBlueprint::paintWorkbench)
        .panel(sprite("panel"))
        .header(sprite("header"))
        .tooltip(sprite("tooltip"))
        .point(Identifier.of(HeistCraft.MOD_ID, "textures/gui/skill/point.png"))
        .experience(sprite("experience_bar"), sprite("experience"))
        .scroller(sprite("scroller_track"), sprite("scroller"), sprite("scroller_hovered"))
        .tabs(sprite("tab"), sprite("tab_hovered"), sprite("tab_selected"))
        .frames(FRAME, sprite("learned"), sprite("available"), sprite("locked"))
        .pips(sprite("pip"), sprite("empty_pip"))
        .slots(sprite("slot"), sprite("empty_slot"), sprite("lifted_slot"), sprite("target_slot"))
        .lines(
            SkillLineStyle.of(
                SkillStroke.textured(
                        STROKE, sprite("faint_chalk_across"), sprite("faint_chalk_down"))
                    .dashed(4, 3),
                SkillStroke.textured(STROKE, sprite("chalk_across"), sprite("chalk_down"))))
        .textColours(WARM_CHALK, BlueprintInk.CHALK, BlueprintInk.LINE)
        .stateColours(WARM_CHALK, GREEN_CHALK, RED_CHALK)
        .rules(BlueprintInk.LINE, INK)
        .shade(SHADE)
        .focus(WARM_CHALK)
        .sounds(
            () -> PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F),
            () -> PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PUT, 1.2F))
        .build();
  }

  static PowerBarLook powerBar() {
    return PowerBarLook.builder()
        .slots(sprite("slot"), sprite("empty_slot"))
        .cooldown(sprite("cooldown"))
        .pageSign(sprite("page_sign"))
        .place(PowerBarPlace.besideHotbar().raisedBy(SkillBlueprint::takenBesideHotbar))
        .keyColour(WARM_CHALK)
        .secondsColour(BlueprintInk.CHALK)
        .build();
  }

  private static int takenBesideHotbar() {
    return Math.max(GunHud.counterHeightOnRight(), WantedHud.heightOnRight());
  }

  private static void paintWorkbench(final DrawContext context, final int width, final int height) {
    PLANKS.paint(context, width, height);
    context.fillGradient(0, 0, width, height, LAMPLIGHT, BENCH_SHADOW);
  }

  private static Identifier sprite(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, "skill/" + name);
  }
}
