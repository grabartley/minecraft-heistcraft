package com.grahambartley.heistcraft.client.render.enemy;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.enemy.EnemyClip;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.AnimationHelper;
import net.minecraft.client.render.entity.animation.Keyframe;
import net.minecraft.client.render.entity.animation.Transformation;
import org.joml.Vector3f;

public final class EnemyClipFile {

  private static final String FOLDER = "/assets/" + HeistCraft.MOD_ID + "/animation/enemy/";
  private static final String SUFFIX = ".animation.json";
  private static final String CATMULL_ROM = "catmullrom";

  private EnemyClipFile() {}

  public static Map<EnemyClip, Animation> read(final String enemy) {
    final String path = FOLDER + enemy + SUFFIX;
    final InputStream source = EnemyClipFile.class.getResourceAsStream(path);
    if (source == null) {
      throw new IllegalStateException("the clip file is missing: " + path);
    }
    try (Reader reader = new InputStreamReader(source, StandardCharsets.UTF_8)) {
      return parse(reader);
    } catch (final IOException | IllegalArgumentException failure) {
      throw new IllegalStateException("the clip file is unreadable: " + path, failure);
    }
  }

  public static Map<EnemyClip, Animation> parse(final Reader reader) {
    final JsonObject animations =
        JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("animations");
    final Map<EnemyClip, Animation> clips = new EnumMap<>(EnemyClip.class);
    animations
        .entrySet()
        .forEach(
            entry ->
                clips.put(
                    EnemyClip.named(entry.getKey()), clip(entry.getValue().getAsJsonObject())));
    return clips;
  }

  private static Animation clip(final JsonObject source) {
    final Animation.Builder builder =
        Animation.Builder.create(source.get("animation_length").getAsFloat());
    if (loops(source)) {
      builder.looping();
    }
    source
        .getAsJsonObject("bones")
        .entrySet()
        .forEach(entry -> addBone(builder, entry.getKey(), entry.getValue().getAsJsonObject()));
    return builder.build();
  }

  private static boolean loops(final JsonObject source) {
    final JsonElement loop = source.get("loop");
    return loop != null && loop.getAsJsonPrimitive().isBoolean() && loop.getAsBoolean();
  }

  private static void addBone(
      final Animation.Builder builder, final String bone, final JsonObject channels) {
    if (channels.has("rotation")) {
      builder.addBoneAnimation(
          bone, track(Transformation.Targets.ROTATE, channels.get("rotation"), true));
    }
    if (channels.has("position")) {
      builder.addBoneAnimation(
          bone, track(Transformation.Targets.TRANSLATE, channels.get("position"), false));
    }
  }

  private static Transformation track(
      final Transformation.Target target, final JsonElement channel, final boolean rotation) {
    final List<Keyframe> keyframes = new ArrayList<>();
    if (channel.isJsonArray()) {
      keyframes.add(
          new Keyframe(
              0.0f,
              vector(channel.getAsJsonArray(), rotation),
              Transformation.Interpolations.LINEAR));
    } else {
      channel
          .getAsJsonObject()
          .entrySet()
          .forEach(
              entry ->
                  keyframes.add(
                      keyframe(Float.parseFloat(entry.getKey()), entry.getValue(), rotation)));
    }
    keyframes.sort(Comparator.comparingDouble(Keyframe::timestamp));
    return new Transformation(target, keyframes.toArray(Keyframe[]::new));
  }

  private static Keyframe keyframe(
      final float time, final JsonElement source, final boolean rotation) {
    if (source.isJsonArray()) {
      return new Keyframe(
          time, vector(source.getAsJsonArray(), rotation), Transformation.Interpolations.LINEAR);
    }
    final JsonObject smooth = source.getAsJsonObject();
    final boolean catmullRom =
        smooth.has("lerp_mode") && CATMULL_ROM.equals(smooth.get("lerp_mode").getAsString());
    return new Keyframe(
        time,
        vector(smooth.getAsJsonArray("post"), rotation),
        catmullRom ? Transformation.Interpolations.CUBIC : Transformation.Interpolations.LINEAR);
  }

  private static Vector3f vector(final JsonArray source, final boolean rotation) {
    final float x = source.get(0).getAsFloat();
    final float y = source.get(1).getAsFloat();
    final float z = source.get(2).getAsFloat();
    return rotation
        ? AnimationHelper.createRotationalVector(x, y, z)
        : AnimationHelper.createTranslationalVector(x, y, z);
  }
}
