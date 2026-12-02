package com.grahambartley.heistcraft.vault.enemy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ClipCueFile {

  private static final String FOLDER = "/assets/" + HeistCraft.MOD_ID + "/animation/enemy/";
  private static final String CLIPS_SUFFIX = ".animation.json";
  private static final String CUES_SUFFIX = ".cues.json";
  private static final Map<String, Map<EnemyClip, ClipCueTrack>> LOADED = new ConcurrentHashMap<>();

  private ClipCueFile() {}

  public static Map<EnemyClip, ClipCueTrack> of(final String enemy) {
    return LOADED.computeIfAbsent(enemy, ClipCueFile::read);
  }

  public static Map<EnemyClip, ClipCueTrack> parse(final Reader clips, final Reader cues) {
    final JsonObject animations =
        JsonParser.parseReader(clips).getAsJsonObject().getAsJsonObject("animations");
    final Map<EnemyClip, ClipCueTrack> tracks = new EnumMap<>(EnemyClip.class);
    JsonParser.parseReader(cues)
        .getAsJsonObject()
        .entrySet()
        .forEach(
            entry ->
                tracks.put(
                    EnemyClip.named(entry.getKey()),
                    track(
                        animations.getAsJsonObject(entry.getKey()),
                        entry.getValue().getAsJsonObject())));
    return tracks;
  }

  private static Map<EnemyClip, ClipCueTrack> read(final String enemy) {
    final String clips = FOLDER + enemy + CLIPS_SUFFIX;
    final String cues = FOLDER + enemy + CUES_SUFFIX;
    try (Reader clipReader = reader(clips);
        Reader cueReader = reader(cues)) {
      return parse(clipReader, cueReader);
    } catch (final IOException | IllegalArgumentException failure) {
      throw new IllegalStateException("the cue track is unreadable: " + cues, failure);
    }
  }

  private static Reader reader(final String path) {
    final InputStream source = ClipCueFile.class.getResourceAsStream(path);
    if (source == null) {
      throw new IllegalStateException("the file is missing: " + path);
    }
    return new InputStreamReader(source, StandardCharsets.UTF_8);
  }

  private static ClipCueTrack track(final JsonObject clip, final JsonObject keys) {
    final List<TimedCue> cues =
        keys.entrySet().stream()
            .flatMap(
                key ->
                    key.getValue().getAsJsonArray().asList().stream()
                        .map(JsonElement::getAsString)
                        .map(EnemyCue::named)
                        .map(cue -> new TimedCue(Float.parseFloat(key.getKey()), cue)))
            .toList();
    return new ClipCueTrack(clip.get("animation_length").getAsFloat(), loops(clip), cues);
  }

  private static boolean loops(final JsonObject clip) {
    final JsonElement loop = clip.get("loop");
    return loop != null && loop.getAsJsonPrimitive().isBoolean() && loop.getAsBoolean();
  }
}
