package com.grahambartley.heistcraft.tools.doormodel.cli;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

final class CliFolders implements AutoCloseable {

  private static final String CUBE =
      "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"north\":"
          + "{\"uv\":[0,0,16,16],\"texture\":\"#all\"}}}";

  final Path home;
  final Path art;
  final Path assets;
  final Path vanilla;
  private final String realHome;

  CliFolders(final Path root) {
    this.home = root.resolve("home");
    this.art = home.resolve("blockbench/heistcraft");
    this.assets = root.resolve("assets");
    this.vanilla = art.resolve("vanilla/assets");
    this.realHome = System.getProperty("user.home");
    try {
      Files.createDirectories(assets);
      Files.createDirectories(vanilla);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    System.setProperty("user.home", home.toString());
  }

  @Override
  public void close() {
    System.setProperty("user.home", realHome);
  }

  CliFolders cell(final String name) {
    texture(assets.resolve("textures/block/oak.png"));
    write(
        assets.resolve("models/block/" + name + ".json"),
        "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":[" + CUBE + "]}");
    return this;
  }

  CliFolders blockstate(final String style, final String json) {
    write(assets.resolve("blockstates/" + style + ".json"), json);
    return this;
  }

  CliFolders leaves(final String style, final String json) {
    write(assets.resolve("door_leaves/" + style + ".json"), json);
    return this;
  }

  CliFolders vanillaTexture(final String name) {
    texture(vanilla.resolve("minecraft/textures/block/" + name + ".png"));
    return this;
  }

  static void texture(final Path file) {
    try {
      Files.createDirectories(file.getParent());
      ImageIO.write(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), "png", file.toFile());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  static Path write(final Path file, final String text) {
    try {
      Files.createDirectories(file.getParent());
      return Files.writeString(file, text, StandardCharsets.UTF_8);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
