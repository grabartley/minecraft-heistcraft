package com.grahambartley.heistcraft.animation;

import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;

public final class MotionClips {

  private static final String FOLDER = "/assets/" + HeistCraft.MOD_ID + "/animation/door/";
  private static final String SUFFIX = ".animation.json";
  private static final Map<String, MotionClip> CLIPS = new ConcurrentHashMap<>();

  private MotionClips() {}

  public static MotionClip of(final Block block) {
    return named(Registries.BLOCK.getId(block).getPath());
  }

  public static MotionClip named(final String name) {
    return CLIPS.computeIfAbsent(name, MotionClips::read);
  }

  private static MotionClip read(final String name) {
    final String path = FOLDER + name + SUFFIX;
    final InputStream source = MotionClips.class.getResourceAsStream(path);
    if (source == null) {
      throw new IllegalStateException("the motion clip is missing: " + path);
    }
    try (Reader reader = new InputStreamReader(source, StandardCharsets.UTF_8)) {
      return MotionClip.parse(reader);
    } catch (final IOException | RuntimeException failure) {
      throw new IllegalStateException("the motion clip is unreadable: " + path, failure);
    }
  }
}
