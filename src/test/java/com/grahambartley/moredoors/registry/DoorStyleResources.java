package com.grahambartley.moredoors.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.block.DoorSegment;
import com.grahambartley.moredoors.block.DutchSplit;
import com.grahambartley.moredoors.dye.DoorDye;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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

  private static final List<String> FLAP_POSES = List.of("", "_open", "_forward", "_back");
  private static final int TALLEST_CHECKED_DOOR = 8;
  private static final String MOD_TEXTURE_PREFIX = MoreDoors.MOD_ID + ":";

  public static final String SLIDING_PANEL_MODEL = "sliding_panel";
  public static final String CURTAIN_PANEL_MODEL = "curtain_panel";
  public static final String DRAWBRIDGE_PANEL_MODEL = "drawbridge_panel";
  public static final int MULTI_BLOCK_VARIANTS = 192;
  public static final int SALOON_VARIANTS = 48;
  public static final int SLIDING_VARIANTS = 48;
  public static final int BOOKSHELF_VARIANTS = 25;
  public static final int DYED_VARIANTS = 192;
  public static final int DUTCH_VARIANTS = 576;
  public static final int PET_VARIANTS = 768;

  public static DoorStyleResources forDefinition(final DoorDefinition definition) {
    return new DoorStyleResources(definition.name(), definition.kind());
  }

  public int variantCount() {
    return switch (kind) {
      case MULTI_BLOCK, VAULT -> MULTI_BLOCK_VARIANTS;
      case BOOKSHELF, CAMOUFLAGE -> BOOKSHELF_VARIANTS;
      case DYED -> DYED_VARIANTS;
      case DUTCH -> DUTCH_VARIANTS;
      case PET -> PET_VARIANTS;
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER, CURTAIN, AUTOMATIC, DRAWBRIDGE -> SLIDING_VARIANTS;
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
      case MULTI_BLOCK, VAULT -> multiBlockModels();
      case BOOKSHELF, CAMOUFLAGE -> bookshelfModels();
      case DYED -> dyedModels();
      case DUTCH -> dutchModels();
      case PET -> petModels();
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER, CURTAIN, AUTOMATIC, DRAWBRIDGE -> slidingModels();
      case SALOON -> saloonModels();
    };
  }

  private List<Path> bookshelfModels() {
    final List<Path> models = new ArrayList<>();
    models.add(blockModel(style + "_closed"));
    for (final String segment : SEGMENTS) {
      for (final String hinge : HINGES) {
        models.add(blockModel(style + "_" + segment + "_" + hinge + "_open"));
      }
    }
    return models;
  }

  private List<Path> dyedModels() {
    final List<Path> models = new ArrayList<>();
    for (final DoorDye dye : DoorDye.values()) {
      for (final String segment : SEGMENTS) {
        for (final String column : COLUMNS) {
          for (final String hinge : HINGES) {
            for (final String swing : SWINGS) {
              models.add(
                  blockModel(
                      style
                          + "_"
                          + dye.asString()
                          + "_"
                          + segment
                          + "_"
                          + column
                          + "_"
                          + hinge
                          + swing));
            }
          }
        }
      }
    }
    return models;
  }

  public static Set<String> dutchSegmentSplits() {
    final Set<String> pairs = new LinkedHashSet<>();
    for (int height = 2; height <= TALLEST_CHECKED_DOOR; height++) {
      for (int row = 0; row < height; row++) {
        pairs.add(
            DoorSegment.forRow(row, height).asString()
                + "_"
                + DutchSplit.forRow(row, height).asString());
      }
    }
    return pairs;
  }

  private List<Path> dutchModels() {
    final List<Path> models = new ArrayList<>();
    for (final String pair : dutchSegmentSplits()) {
      for (final String column : COLUMNS) {
        for (final String hinge : HINGES) {
          for (final String swing : SWINGS) {
            models.add(blockModel(style + "_" + pair + "_" + column + "_" + hinge + swing));
          }
        }
      }
    }
    return models;
  }

  private List<Path> petModels() {
    final List<Path> models = new ArrayList<>(multiBlockModels());
    for (final String column : COLUMNS) {
      for (final String hinge : HINGES) {
        for (final String pose : FLAP_POSES) {
          models.add(blockModel(style + "_flap_" + column + "_" + hinge + pose));
        }
      }
    }
    return models;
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

  public List<Path> textures() {
    final Set<Path> textures = new LinkedHashSet<>();
    final List<Path> models = new ArrayList<>(blockModels());
    models.add(itemModel());
    for (final Path model : models) {
      for (final String texture : texturesNamedBy(model)) {
        if (texture.startsWith(MOD_TEXTURE_PREFIX)) {
          textures.add(
              ASSETS
                  .resolve("textures")
                  .resolve(texture.substring(MOD_TEXTURE_PREFIX.length()) + ".png"));
        }
      }
    }
    textures.add(itemTexture());
    return List.copyOf(textures);
  }

  public static List<String> texturesNamedBy(final Path model) {
    if (!Files.isRegularFile(model)) {
      return List.of();
    }
    try {
      final JsonObject textures =
          JsonParser.parseString(Files.readString(model, StandardCharsets.UTF_8))
              .getAsJsonObject()
              .getAsJsonObject("textures");
      if (textures == null) {
        return List.of();
      }
      return textures.entrySet().stream()
          .map(entry -> entry.getValue().getAsString())
          .filter(texture -> !texture.startsWith("#"))
          .toList();
    } catch (final IOException failure) {
      throw new UncheckedIOException(failure);
    }
  }

  public Set<String> texturesDrawn() {
    final Set<String> drawn = new LinkedHashSet<>();
    blockModels().forEach(model -> drawn.addAll(texturesDrawnBy(model)));
    return drawn;
  }

  public static Set<String> texturesDrawnBy(final Path model) {
    if (!Files.isRegularFile(model)) {
      return Set.of();
    }
    try {
      final JsonObject document =
          JsonParser.parseString(Files.readString(model, StandardCharsets.UTF_8)).getAsJsonObject();
      if (!document.has("elements") || !document.has("textures")) {
        return Set.of();
      }
      final JsonObject textures = document.getAsJsonObject("textures");
      final Set<String> drawn = new LinkedHashSet<>();
      for (final JsonElement element : document.getAsJsonArray("elements")) {
        for (final var face : element.getAsJsonObject().getAsJsonObject("faces").asMap().values()) {
          final String slot = face.getAsJsonObject().get("texture").getAsString().substring(1);
          if (textures.has(slot)) {
            drawn.add(textures.get(slot).getAsString());
          }
        }
      }
      return drawn;
    } catch (final IOException failure) {
      throw new UncheckedIOException(failure);
    }
  }

  public List<Path> panelTextures() {
    final List<Path> panels = new ArrayList<>();
    for (final String segment : SEGMENTS) {
      for (final String column : COLUMNS) {
        panels.add(blockTexture(style + "_" + segment + "_" + column));
      }
    }
    return panels;
  }

  public static Path blockTexture(final String name) {
    return ASSETS.resolve("textures/block").resolve(name + ".png");
  }

  private Path itemTexture() {
    return ASSETS.resolve("textures/item").resolve(style + ".png");
  }

  private List<Path> requiredSharedModels() {
    return switch (kind) {
      case MULTI_BLOCK, BOOKSHELF, DYED, DUTCH, PET, VAULT -> sharedBlockModels();
      case SLIDING, PORTCULLIS, ROLLER_SHUTTER, AUTOMATIC ->
          List.of(blockModel(SLIDING_PANEL_MODEL));
      case CURTAIN -> List.of(blockModel(CURTAIN_PANEL_MODEL));
      case DRAWBRIDGE -> List.of(blockModel(DRAWBRIDGE_PANEL_MODEL));
      case SALOON, CAMOUFLAGE -> List.of();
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
