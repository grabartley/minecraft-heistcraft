package com.grahambartley.moredoors.registry;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.art.ShippedSprite;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Identifier;

public record DoorStyleResources(String style) {

  public static final Path RESOURCE_ROOT = Path.of("src/main/resources");
  public static final Path ART_ROOT = Path.of("art");

  private static final Path ASSETS = RESOURCE_ROOT.resolve("assets").resolve(MoreDoors.MOD_ID);
  private static final Path DATA = RESOURCE_ROOT.resolve("data").resolve(MoreDoors.MOD_ID);
  private static final Path VANILLA_TAGS = RESOURCE_ROOT.resolve("data/minecraft/tags");
  private static final List<String> HALVES = List.of("bottom", "top");
  private static final List<String> HINGES = List.of("left", "right");
  private static final List<String> SWINGS = List.of("", "_open");

  public String id() {
    return Identifier.of(MoreDoors.MOD_ID, style).toString();
  }

  public String translationKey() {
    return "block." + MoreDoors.MOD_ID + "." + style;
  }

  public Path blockstate() {
    return ASSETS.resolve("blockstates").resolve(style + ".json");
  }

  public List<Path> blockModels() {
    final List<Path> models = new ArrayList<>();
    for (final String half : HALVES) {
      for (final String hinge : HINGES) {
        for (final String swing : SWINGS) {
          models.add(blockModel(style + "_" + half + "_" + hinge + swing));
        }
      }
    }
    return models;
  }

  public Path blockModel(final String name) {
    return ASSETS.resolve("models/block").resolve(name + ".json");
  }

  public Path itemModel() {
    return ASSETS.resolve("models/item").resolve(style + ".json");
  }

  public Path recipe() {
    return DATA.resolve("recipe").resolve(style + ".json");
  }

  public Path recipeAdvancement() {
    return DATA.resolve("advancement/recipes/redstone").resolve(style + ".json");
  }

  public Path lootTable() {
    return DATA.resolve("loot_table/blocks").resolve(style + ".json");
  }

  public List<ShippedSprite> sprites() {
    final List<ShippedSprite> sprites = new ArrayList<>();
    for (final String half : HALVES) {
      sprites.add(
          new ShippedSprite(
              ART_ROOT.resolve("block").resolve(style + "_" + half + ".sprite.txt"),
              ASSETS.resolve("textures/block").resolve(style + "_" + half + ".png")));
    }
    sprites.add(
        new ShippedSprite(
            ART_ROOT.resolve("item").resolve(style + ".sprite.txt"),
            ASSETS.resolve("textures/item").resolve(style + ".png")));
    return sprites;
  }

  public List<Path> requiredFiles() {
    final List<Path> files = new ArrayList<>();
    files.add(blockstate());
    files.addAll(blockModels());
    files.add(itemModel());
    files.add(recipe());
    files.add(recipeAdvancement());
    files.add(lootTable());
    for (final ShippedSprite sprite : sprites()) {
      files.add(sprite.source());
      files.add(sprite.shipped());
    }
    return files;
  }

  public List<Path> missingFiles() {
    return requiredFiles().stream().filter(path -> !Files.isRegularFile(path)).toList();
  }

  public static Path blockTag(final String name) {
    return VANILLA_TAGS.resolve("block").resolve(name + ".json");
  }

  public static Path itemTag(final String name) {
    return VANILLA_TAGS.resolve("item").resolve(name + ".json");
  }

  public static List<String> tagValues(final Path tag) throws IOException {
    if (!Files.isRegularFile(tag)) {
      return List.of();
    }
    final JsonObject parsed =
        new Gson().fromJson(Files.readString(tag, StandardCharsets.UTF_8), JsonObject.class);
    return parsed.getAsJsonArray("values").asList().stream()
        .map(entry -> entry.getAsString())
        .toList();
  }
}
