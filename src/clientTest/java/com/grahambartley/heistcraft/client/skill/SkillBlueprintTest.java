package com.grahambartley.heistcraft.client.skill;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.shared.skills.client.api.PowerBarLook;
import com.grahambartley.shared.skills.client.api.SkillStroke;
import com.grahambartley.shared.skills.client.api.SkillTheme;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SkillBlueprintTest {

  private static final Path ASSETS = Path.of("src/main/resources/assets/heistcraft");

  @ParameterizedTest
  @MethodSource("sprites")
  @DisplayName("every sprite the screen and the bar draw is one of HeistCraft's own")
  void spriteExists(final Identifier sprite) {
    assertTrue(
        Files.isRegularFile(ASSETS.resolve("textures/gui/sprites/" + path(sprite) + ".png")));
  }

  @Test
  @DisplayName("the icon of a skill point is one of HeistCraft's own")
  void pointExists() {
    assertTrue(Files.isRegularFile(ASSETS.resolve(path(SkillBlueprint.theme().point()))));
  }

  private static String path(final Identifier id) {
    assertTrue(id.getNamespace().equals("heistcraft"), id.toString());
    return id.getPath();
  }

  private static Stream<Identifier> sprites() {
    final SkillTheme theme = SkillBlueprint.theme();
    final PowerBarLook bar = SkillBlueprint.powerBar();
    return Stream.concat(
        Stream.of(
            theme.panel(),
            theme.header(),
            theme.tooltip().orElseThrow(),
            theme.experienceBar(),
            theme.experienceFill(),
            theme.scrollerTrack(),
            theme.scroller(),
            theme.hoveredScroller(),
            theme.tab(),
            theme.hoveredTab(),
            theme.selectedTab(),
            theme.learnedFrame(),
            theme.availableFrame(),
            theme.lockedFrame(),
            theme.rankPip(),
            theme.emptyPip(),
            theme.slot(),
            theme.emptySlot(),
            theme.liftedSlot(),
            theme.targetSlot(),
            bar.slot(),
            bar.emptySlot(),
            bar.cooldown(),
            bar.pageSign()),
        Stream.of(theme.lines().unlit(), theme.lines().lit())
            .map(SkillStroke::sprites)
            .flatMap(sprites -> sprites.stream())
            .flatMap(sprites -> Stream.of(sprites.across(), sprites.down())));
  }
}
