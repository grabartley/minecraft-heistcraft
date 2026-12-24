package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SkillNoticesTest {

  private static final String SHARED_NAMES = "/assets/gb_skills/lang/en_us.json";

  @Test
  @DisplayName("the notice of a new point names the shared key that opens the skill screen")
  void namesTheSkillKey() throws IOException {
    try (InputStream file = SkillNotices.class.getResourceAsStream(SHARED_NAMES);
        InputStreamReader reader = new InputStreamReader(file, StandardCharsets.UTF_8)) {
      final JsonObject names = JsonParser.parseReader(reader).getAsJsonObject();
      assertEquals("Skill Screen", names.get(SkillNotices.SKILL_KEY).getAsString());
    }
  }
}
