package com.grahambartley.heistcraft.registry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public record DoorStyleResources(String style, DoorKind kind) {

  public static final Path RESOURCE_ROOT = Path.of("src/main/resources");

  private static final Path ASSETS = RESOURCE_ROOT.resolve("assets").resolve(HeistCraft.MOD_ID);
  private static final Path DATA = RESOURCE_ROOT.resolve("data").resolve(HeistCraft.MOD_ID);
  private static final List<String> SEGMENTS = List.of("bottom", "middle", "top");
  private static final List<String> COLUMNS = List.of("only", "first", "inner", "last");
  private static final List<String> HINGES = List.of("left", "right");
  private static final List<String> SWINGS = List.of("", "_open");
  private static final List<String> SALOON_SEGMENTS = List.of("bottom", "top");
  private static final List<String> SALOON_SWINGS = List.of("");

  private static final String MOD_TEXTURE_PREFIX = HeistCraft.MOD_ID + ":";

  public static final int VAULT_VARIANTS = 192;
  public static final int SALOON_VARIANTS = 48;
  public static final int BOOKSHELF_VARIANTS = 25;
  public static final int COMPOSED_VARIANTS = 1;

  public static DoorStyleResources forDefinition(final DoorDefinition definition) {
    return new DoorStyleResources(definition.name(), definition.kind());
  }

  public int variantCount() {
    if (composed()) {
      return COMPOSED_VARIANTS;
    }
    return switch (kind) {
      case BOOKSHELF, CAMOUFLAGE -> BOOKSHELF_VARIANTS;
      case SALOON -> SALOON_VARIANTS;
      case VAULT -> VAULT_VARIANTS;
      default -> throw new IllegalStateException(kind + " is composed");
    };
  }

  public boolean composed() {
    return switch (kind) {
      case BOOKSHELF, CAMOUFLAGE, VAULT, SALOON -> false;
      case MULTI_BLOCK,
              DYED,
              DUTCH,
              PET,
              SLIDING,
              PORTCULLIS,
              ROLLER_SHUTTER,
              CURTAIN,
              AUTOMATIC,
              DRAWBRIDGE ->
          true;
    };
  }

  public String id() {
    return Identifier.of(HeistCraft.MOD_ID, style).toString();
  }

  public String translationKey() {
    return "block." + HeistCraft.MOD_ID + "." + style;
  }

  public Path blockstate() {
    return ASSETS.resolve("blockstates").resolve(style + ".json");
  }

  public List<Path> blockModels() {
    if (composed()) {
      return List.of(blockModel(style));
    }
    return switch (kind) {
      case BOOKSHELF, CAMOUFLAGE -> bookshelfModels();
      case SALOON -> saloonModels();
      case VAULT -> vaultModels();
      default -> throw new IllegalStateException(kind + " is composed");
    };
  }

  public Path leafIndex() {
    return ASSETS.resolve("door_leaves").resolve(style + ".json");
  }

  public JsonObject readLeafIndex() {
    try {
      return JsonParser.parseString(Files.readString(leafIndex())).getAsJsonObject();
    } catch (final IOException failure) {
      throw new UncheckedIOException(failure);
    }
  }

  public static List<String> leafStyles() {
    try (Stream<Path> indexes = Files.list(ASSETS.resolve("door_leaves"))) {
      return indexes
          .map(index -> index.getFileName().toString().replace(".json", ""))
          .sorted()
          .toList();
    } catch (final IOException failure) {
      throw new UncheckedIOException(failure);
    }
  }

  public List<Path> leafPieces() {
    final Path folder = ASSETS.resolve("models/block/leaf").resolve(style);
    if (!Files.isDirectory(folder)) {
      return List.of();
    }
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(Files::isRegularFile).sorted().toList();
    } catch (final IOException failure) {
      throw new UncheckedIOException(failure);
    }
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

  private List<Path> vaultModels() {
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
    return model(Identifier.of(HeistCraft.MOD_ID, "block/" + name));
  }

  public static Path model(final Identifier id) {
    return RESOURCE_ROOT
        .resolve("assets")
        .resolve(id.getNamespace())
        .resolve("models")
        .resolve(id.getPath() + ".json");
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
    final List<Path> models = new ArrayList<>(drawnModels());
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

  private List<Path> drawnModels() {
    final List<Path> models = new ArrayList<>(blockModels());
    models.addAll(leafPieces());
    return models;
  }

  public Set<String> texturesDrawn() {
    final Set<String> drawn = new LinkedHashSet<>();
    drawnModels().forEach(model -> drawn.addAll(texturesDrawnBy(model)));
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

  public List<Path> requiredFiles() {
    final List<Path> files = new ArrayList<>();
    files.add(blockstate());
    if (composed()) {
      files.add(leafIndex());
    }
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
