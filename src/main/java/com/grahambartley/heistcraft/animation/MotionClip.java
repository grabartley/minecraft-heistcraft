package com.grahambartley.heistcraft.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public record MotionClip(float seconds, List<MotionClip.Key> keys) {

  public static final String CLIP = "open";
  private static final String SMOOTH = "catmullrom";

  public record Key(float time, Vec3d value, boolean smooth) {}

  public MotionClip {
    keys = List.copyOf(keys);
    if (keys.isEmpty() || keys.getLast().value().lengthSquared() == 0.0) {
      throw new IllegalArgumentException("a motion clip must end away from where it starts");
    }
  }

  public static MotionClip parse(final Reader reader) {
    final JsonObject clip =
        JsonParser.parseReader(reader)
            .getAsJsonObject()
            .getAsJsonObject("animations")
            .getAsJsonObject(CLIP);
    final JsonObject bones = clip.getAsJsonObject("bones");
    if (bones.size() != 1) {
      throw new IllegalArgumentException("a motion clip moves exactly one bone");
    }
    final JsonObject channels = bones.entrySet().iterator().next().getValue().getAsJsonObject();
    if (channels.size() != 1) {
      throw new IllegalArgumentException("a motion clip moves its bone on exactly one channel");
    }
    final JsonElement channel = channels.entrySet().iterator().next().getValue();
    final List<Key> keys = new ArrayList<>();
    channel
        .getAsJsonObject()
        .entrySet()
        .forEach(entry -> keys.add(key(Float.parseFloat(entry.getKey()), entry.getValue())));
    keys.sort(Comparator.comparingDouble(Key::time));
    return new MotionClip(clip.get("animation_length").getAsFloat(), keys);
  }

  public double fractionAt(final double progress) {
    final Vec3d end = keys.getLast().value();
    return valueAt(progress * seconds).dotProduct(end) / end.lengthSquared();
  }

  public double amountAt(final double progress) {
    return fractionAt(progress) * keys.getLast().value().length();
  }

  Vec3d valueAt(final double time) {
    int next = 0;
    while (next < keys.size() && keys.get(next).time() <= time) {
      next++;
    }
    if (next == 0) {
      return keys.getFirst().value();
    }
    if (next == keys.size()) {
      return keys.getLast().value();
    }
    final Key from = keys.get(next - 1);
    final Key to = keys.get(next);
    final double t = (time - from.time()) / (to.time() - from.time());
    if (!from.smooth() && !to.smooth()) {
      return from.value().lerp(to.value(), t);
    }
    final Vec3d before = keys.get(Math.max(0, next - 2)).value();
    final Vec3d after = keys.get(Math.min(keys.size() - 1, next + 1)).value();
    return catmullRom(before, from.value(), to.value(), after, t);
  }

  private static Vec3d catmullRom(
      final Vec3d p0, final Vec3d p1, final Vec3d p2, final Vec3d p3, final double t) {
    final double t2 = t * t;
    final double t3 = t2 * t;
    return p1.multiply(2.0)
        .add(p2.subtract(p0).multiply(t))
        .add(
            p0.multiply(2.0)
                .subtract(p1.multiply(5.0))
                .add(p2.multiply(4.0))
                .subtract(p3)
                .multiply(t2))
        .add(p1.multiply(3.0).subtract(p0).subtract(p2.multiply(3.0)).add(p3).multiply(t3))
        .multiply(0.5);
  }

  private static Key key(final float time, final JsonElement source) {
    if (source.isJsonArray()) {
      return new Key(time, vector(source.getAsJsonArray()), false);
    }
    final JsonObject smooth = source.getAsJsonObject();
    return new Key(
        time,
        vector(smooth.getAsJsonArray("post")),
        smooth.has("lerp_mode") && SMOOTH.equals(smooth.get("lerp_mode").getAsString()));
  }

  private static Vec3d vector(final JsonArray source) {
    return new Vec3d(
        source.get(0).getAsDouble(), source.get(1).getAsDouble(), source.get(2).getAsDouble());
  }
}
