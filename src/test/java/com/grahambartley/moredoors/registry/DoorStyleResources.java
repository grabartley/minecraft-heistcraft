package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.art.ShippedSprite;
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
  private static final List<String> SEGMENTS = List.of("bottom", "middle", "top");
  private static final List<String> COLUMNS = List.of("only", "first", "inner", "last");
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
    for (final String segment : SEGMENTS) {
      for (final String column : COLUMNS) {
        for (final String hinge : HINGES) {
          for (final String swing : SWINGS) {
            models.add(blockModel(style + "_" + segment + "_" + column + "_" + hinge + swing));
          }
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
    for (final String segment : SEGMENTS) {
      for (final String column : COLUMNS) {
        final String name = style + "_" + segment + "_" + column;
        sprites.add(
            new ShippedSprite(
                ART_ROOT.resolve("block").resolve(name + ".sprite.txt"),
                ASSETS.resolve("textures/block").resolve(name + ".png")));
      }
    }
    sprites.add(
        new ShippedSprite(
            ART_ROOT.resolve("item").resolve(style + ".sprite.txt"),
            ASSETS.resolve("textures/item").resolve(style + ".png")));
    return sprites;
  }

  public static List<Path> sharedBlockModels() {
    final List<Path> shared = new ArrayList<>();
    for (final String hinge : HINGES) {
      for (final String swing : SWINGS) {
        shared.add(
            ASSETS.resolve("models/block").resolve("door_middle_" + hinge + swing + ".json"));
      }
    }
    return shared;
  }

  public List<Path> requiredFiles() {
    final List<Path> files = new ArrayList<>(sharedBlockModels());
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
}
