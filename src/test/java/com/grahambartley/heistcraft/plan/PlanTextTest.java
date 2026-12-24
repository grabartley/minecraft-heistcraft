package com.grahambartley.heistcraft.plan;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.Role;
import com.grahambartley.heistcraft.plan.board.PlanRefusal;
import com.grahambartley.heistcraft.plan.follow.PlanVerdict;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class PlanTextTest {

  private static final Path ENGLISH =
      Path.of("src/main/resources/assets/heistcraft/lang/en_us.json");

  private static Stream<Text> everyLine() {
    return Stream.of(
            Arrays.stream(Approach.values())
                .flatMap(way -> Stream.of(PlanText.approach(way), PlanText.approachHint(way))),
            Arrays.stream(VaultWay.values()).map(PlanText::way),
            Stream.concat(
                    Stream.of(Optional.<Role>empty()),
                    Arrays.stream(Role.values()).map(Optional::of))
                .map(PlanText::role),
            Arrays.stream(PlanRefusal.values()).map(PlanText::refused),
            Arrays.stream(PlanVerdict.values())
                .map(verdict -> PlanText.verdict(verdict, List.of("Ada"))),
            Stream.of(PlanText.bonus(3)))
        .flatMap(lines -> lines);
  }

  @ParameterizedTest
  @MethodSource("everyLine")
  @DisplayName("every line a plan can say is written")
  void written(final Text line) throws IOException {
    final JsonObject english = JsonParser.parseString(Files.readString(ENGLISH)).getAsJsonObject();

    assertTrue(english.has(((TranslatableTextContent) line.getContent()).getKey()));
  }
}
