package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

final class PreviewAssets {

  static final String CUBE =
      "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"north\":{\"texture\":\"#all\"}}}";

  static final String UV_CUBE =
      "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"north\":"
          + "{\"uv\":[0,0,16,16],\"texture\":\"#all\"}}}";

  final Path assets;
  final Path vanilla;

  PreviewAssets(final Path root) {
    this.assets = root.resolve("assets");
    this.vanilla = root.resolve("vanilla");
  }

  Stage stage() {
    return new Stage(assets, vanilla);
  }

  PreviewAssets model(final String path, final String json) {
    write(assets.resolve("models").resolve(path + ".json"), json);
    return this;
  }

  PreviewAssets vanillaModel(final String path, final String json) {
    write(vanilla.resolve("minecraft/models").resolve(path + ".json"), json);
    return this;
  }

  PreviewAssets blockstate(final String style, final String json) {
    write(assets.resolve("blockstates").resolve(style + ".json"), json);
    return this;
  }

  PreviewAssets leaves(final String style, final String json) {
    write(assets.resolve("door_leaves").resolve(style + ".json"), json);
    return this;
  }

  PreviewAssets texture(final String path, final int width, final int height) {
    png(assets.resolve("textures").resolve(path + ".png"), width, height);
    return this;
  }

  PreviewAssets vanillaTexture(final String path, final int width, final int height) {
    png(vanilla.resolve("minecraft/textures").resolve(path + ".png"), width, height);
    return this;
  }

  PreviewAssets cell(final String name, final String texture) {
    return cell(name, texture, CUBE);
  }

  PreviewAssets cell(final String name, final String texture, final String cube) {
    return model(
        "block/" + name,
        "{\"textures\":{\"all\":\"" + texture + "\"},\"elements\":[" + cube + "]}");
  }

  static void png(final Path file, final int width, final int height) {
    try {
      Files.createDirectories(file.getParent());
      ImageIO.write(
          new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB), "png", file.toFile());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static void write(final Path file, final String text) {
    try {
      Files.createDirectories(file.getParent());
      Files.writeString(file, text, StandardCharsets.UTF_8);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
