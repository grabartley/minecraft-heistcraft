package com.grahambartley.heistcraft.skill;

import com.google.gson.JsonParser;
import com.grahambartley.shared.skills.api.Skill;
import com.grahambartley.shared.skills.api.SkillBranch;
import com.grahambartley.shared.skills.api.SkillData;
import com.grahambartley.shared.skills.api.SkillTree;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class ShippedSkills {

  private static final Path FOLDER = Path.of("src/main/resources/data/heistcraft/gb_skills");
  private static final String SUFFIX = ".json";

  static {
    Objects.requireNonNull(HeistSkills.POOL);
    NotReady.register();
  }

  private ShippedSkills() {}

  public static SkillData data() {
    return SkillData.of(
        read("tree", SkillTree.CODEC),
        read("branch", SkillBranch.CODEC),
        read("skill", Skill.CODEC));
  }

  public static Identifier id(final String path) {
    return Identifier.of("heistcraft", path);
  }

  private static <T> Map<Identifier, T> read(final String kind, final Codec<T> codec) {
    final Path folder = FOLDER.resolve(kind);
    final Map<Identifier, T> found = new HashMap<>();
    try (Stream<Path> files = Files.walk(folder)) {
      for (final Path file : files.filter(path -> path.toString().endsWith(SUFFIX)).toList()) {
        final String path = folder.relativize(file).toString().replace(SUFFIX, "");
        found.put(
            id(path),
            codec
                .parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(file)))
                .getOrThrow());
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return found;
  }
}
