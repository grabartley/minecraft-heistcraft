package com.grahambartley.heistcraft.client.pose;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class PickPoseTracks {

  public static final String LOCKPICK_POSE_PATH =
      "/assets/" + HeistCraft.MOD_ID + "/animation/lockpick_pose.json";

  private static volatile PickPoseTrack lockpickPose;

  private PickPoseTracks() {}

  public static PickPoseTrack lockpickPose() {
    PickPoseTrack loaded = lockpickPose;
    if (loaded == null) {
      synchronized (PickPoseTracks.class) {
        loaded = lockpickPose;
        if (loaded == null) {
          loaded = read(LOCKPICK_POSE_PATH);
          lockpickPose = loaded;
        }
      }
    }
    return loaded;
  }

  private static PickPoseTrack read(final String path) {
    final InputStream source = PickPoseTracks.class.getResourceAsStream(path);
    if (source == null) {
      throw new IllegalStateException("the pose asset is missing: " + path);
    }
    try (Reader reader = new InputStreamReader(source, StandardCharsets.UTF_8)) {
      return parse(reader);
    } catch (final IOException | IllegalArgumentException failure) {
      throw new IllegalStateException("the pose asset is unreadable: " + path, failure);
    }
  }

  public static PickPoseTrack parse(final Reader reader) {
    final JsonObject root = object(parsed(reader), "the pose source");
    final PickPoseFrame rest =
        root.has("rest") ? frame(object(root.get("rest"), "rest")) : PickPoseFrame.REST;
    final JsonElement keyframeSource = required(root, "keyframes");
    if (!keyframeSource.isJsonArray()) {
      throw new IllegalArgumentException("keyframes must be an array");
    }
    final JsonArray entries = keyframeSource.getAsJsonArray();
    final List<PickPoseKeyframe> keyframes = new ArrayList<>(entries.size());
    for (final JsonElement entry : entries) {
      final JsonObject keyframe = object(entry, "a keyframe");
      keyframes.add(new PickPoseKeyframe(integer(keyframe, "tick"), frame(keyframe)));
    }
    return new PickPoseTrack(integer(root, "loop_ticks"), rest, keyframes);
  }

  private static PickPoseFrame frame(final JsonObject source) {
    return new PickPoseFrame(
        bone(source, "body"),
        bone(source, "head"),
        bone(source, "left_arm"),
        bone(source, "right_arm"));
  }

  private static BonePose bone(final JsonObject source, final String name) {
    if (!source.has(name)) {
      return BonePose.NEUTRAL;
    }
    final JsonObject bone = object(source.get(name), name);
    return new BonePose(
        decimal(bone, "pitch", name), decimal(bone, "yaw", name), decimal(bone, "roll", name));
  }

  private static JsonElement parsed(final Reader reader) {
    try {
      return JsonParser.parseReader(reader);
    } catch (final JsonSyntaxException failure) {
      throw new IllegalArgumentException("the pose source is not valid json", failure);
    }
  }

  private static JsonObject object(final JsonElement element, final String what) {
    if (element == null || !element.isJsonObject()) {
      throw new IllegalArgumentException(what + " must be an object");
    }
    return element.getAsJsonObject();
  }

  private static JsonElement required(final JsonObject source, final String name) {
    final JsonElement value = source.get(name);
    if (value == null) {
      throw new IllegalArgumentException("the pose source is missing " + name);
    }
    return value;
  }

  private static int integer(final JsonObject source, final String name) {
    final float value = number(required(source, name), name);
    if (value != Math.round(value)) {
      throw new IllegalArgumentException(name + " must be a whole number of ticks: " + value);
    }
    return Math.round(value);
  }

  private static float decimal(final JsonObject source, final String name, final String bone) {
    final JsonElement value = source.get(name);
    if (value == null) {
      throw new IllegalArgumentException(bone + " is missing " + name);
    }
    return number(value, bone + " " + name);
  }

  private static float number(final JsonElement value, final String what) {
    if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
      throw new IllegalArgumentException(what + " must be a number");
    }
    return value.getAsFloat();
  }
}
