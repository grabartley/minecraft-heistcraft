package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Identifier;

public record DoorStyleResources(String style, DoorKind kind) {

  public static final Path RESOURCE_ROOT = Path.of("src/main/resources");

  private static final Path ASSETS = RESOURCE_ROOT.resolve("assets").resolve(MoreDoors.MOD_ID);
  private static final Path DATA = RESOURCE_ROOT.resolve("data").resolve(MoreDoors.MOD_ID);
  private static final List<String> SEGMENTS = List.of("bottom", "middle", "top");
  private static final List<String> COLUMNS = List.of("only", "first", "inner", "last");
  private static final List<String> HINGES = List.of("left", "right");
  private static final List<String> SWINGS = List.of("", "_open");
  private static final List<String> SALOON_SEGMENTS = List.of("bottom", "top");
  private static final List<String> SALOON_SWINGS = List.of("", "_forward", "_back");
  private static final List<String> SALOON_COLUMNS = List.of("only");

  public static final String SLIDING_PANEL_MODEL = "sliding_panel";
  public static final int MULTI_BLOCK_VARIANTS = 192;
  public static final int SALOON_VARIANTS = 48;
  public static final int SLIDING_VARIANTS = 48;

  public static DoorStyleResources forDefinition(final DoorDefinition definition) {
    return new DoorStyleResources(definition.name(), definition.kind());
  }

  public int variantCount() {
    return switch (kind) {
      case MULTI_BLOCK -> MULTI_BLOCK_VARIANTS;
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER -> SLIDING_VARIANTS;
      case SALOON -> SALOON_VARIANTS;
    };
  }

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
    return switch (kind) {
      case MULTI_BLOCK -> multiBlockModels();
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER -> slidingModels();
      case SALOON -> saloonModels();
    };
  }

  private List<Path> saloonModels() {
    final List<Path> models = new ArrayList<>();
    for (final String segment : SALOON_SEGMENTS) {
      for (final String hinge : HINGES) {
        for (final String swing : SALOON_SWINGS) {
          models.add(blockModel(style + "_" + segment + "_" + hinge + swing));
        }
      }
    }
    return models;
  }

  private List<Path> slidingModels() {
    final List<Path> models = new ArrayList<>();
    for (final String segment : SEGMENTS) {
      for (final String column : COLUMNS) {
        models.add(blockModel(style + "_" + segment + "_" + column));
      }
    }
    return models;
  }

  private List<Path> multiBlockModels() {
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

  private List<Path> textures() {
    final List<Path> textures = new ArrayList<>();
    for (final String segment : textureSegments()) {
      for (final String column : textureColumns()) {
        textures.add(blockTexture(style + "_" + segment + "_" + column));
      }
    }
    textures.add(itemTexture());
    return textures;
  }

  private Path blockTexture(final String name) {
    return ASSETS.resolve("textures/block").resolve(name + ".png");
  }

  private Path itemTexture() {
    return ASSETS.resolve("textures/item").resolve(style + ".png");
  }

  private List<String> textureSegments() {
    return switch (kind) {
      case MULTI_BLOCK, SLIDING, PORTCULLIS, ROLLER_SHUTTER -> SEGMENTS;
      case SALOON -> SALOON_SEGMENTS;
    };
  }

  private List<String> textureColumns() {
    return switch (kind) {
      case MULTI_BLOCK, SLIDING, PORTCULLIS, ROLLER_SHUTTER -> COLUMNS;
      case SALOON -> SALOON_COLUMNS;
    };
  }

  private List<Path> requiredSharedModels() {
    return switch (kind) {
      case MULTI_BLOCK -> sharedBlockModels();
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER -> List.of(blockModel(SLIDING_PANEL_MODEL));
      case SALOON -> List.of();
    };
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
    final List<Path> files = new ArrayList<>(requiredSharedModels());
    files.add(blockstate());
    files.addAll(blockModels());
    files.add(itemModel());
    files.add(recipe());
    files.add(recipeAdvancement());
    files.add(lootTable());
    files.addAll(textures());
    return files;
  }

  @Override
  public String toString() {
    return style;
  }

  public List<Path> missingFiles() {
    return requiredFiles().stream().filter(path -> !Files.isRegularFile(path)).toList();
  }
}
