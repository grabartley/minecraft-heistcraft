package com.grahambartley.moredoors.client.pose;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class PickPoseTracks {

  public static final String LOCKPICK_POSE_PATH = "/assets/more-doors/animation/lockpick_pose.json";

  private PickPoseTracks() {}

  public static PickPoseTrack lockpickPose() {
    final InputStream source = PickPoseTracks.class.getResourceAsStream(LOCKPICK_POSE_PATH);
    if (source == null) {
      throw new IllegalStateException("the lockpick pose asset is missing");
    }
    try (Reader reader = new InputStreamReader(source, StandardCharsets.UTF_8)) {
      return parse(reader);
    } catch (final IOException failure) {
      throw new IllegalStateException("the lockpick pose asset is unreadable", failure);
    }
  }

  public static PickPoseTrack parse(final Reader reader) {
    final JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
    final int loopTicks = root.get("loop_ticks").getAsInt();
    final PickPoseFrame rest =
        root.has("rest") ? frame(root.getAsJsonObject("rest")) : PickPoseFrame.REST;
    final JsonArray entries = root.getAsJsonArray("keyframes");
    final List<PickPoseKeyframe> keyframes = new ArrayList<>(entries.size());
    for (final JsonElement entry : entries) {
      final JsonObject keyframe = entry.getAsJsonObject();
      keyframes.add(new PickPoseKeyframe(keyframe.get("tick").getAsInt(), frame(keyframe)));
    }
    return new PickPoseTrack(loopTicks, rest, keyframes);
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
    final JsonObject bone = source.getAsJsonObject(name);
    return new BonePose(
        bone.get("pitch").getAsFloat(),
        bone.get("yaw").getAsFloat(),
        bone.get("roll").getAsFloat());
  }
}
