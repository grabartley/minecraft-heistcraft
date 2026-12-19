package com.grahambartley.heistcraft.gametest.audit;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtSizeTracker;

public final class TemplateFiles {

  public static final String EXEMPTIONS = "audit_exemptions";
  private static final String MOD = "heistcraft:";
  private static final String JIGSAW = "minecraft:jigsaw";
  private static final String BURY = "bury";
  private static final String VAULT = "vault";
  private static final String DEPOSIT_BOXES = "deposit_boxes";

  private TemplateFiles() {}

  public static TemplateLibrary library(final Path dataRoot) throws IOException {
    final Map<String, Template> templates = new HashMap<>();
    final Path structures = dataRoot.resolve("structure");
    try (Stream<Path> files = Files.walk(structures)) {
      for (final Path file : files.filter(TemplateFiles::isTemplate).toList()) {
        final String relative = structures.relativize(file).toString().replace('\\', '/');
        final String path = relative.substring(0, relative.length() - ".nbt".length());
        templates.put(path, read(path, file));
      }
    }
    return new TemplateLibrary(templates, pools(dataRoot), structures(dataRoot));
  }

  private static boolean isTemplate(final Path file) {
    return file.toString().endsWith(".nbt");
  }

  public static Template read(final String path, final Path file) throws IOException {
    try (InputStream in = Files.newInputStream(file)) {
      return parse(path, NbtIo.readCompressed(in, NbtSizeTracker.ofUnlimitedBytes()));
    }
  }

  public static Template parse(final String path, final NbtCompound root) {
    final NbtList palette = root.getList("palette", NbtElement.COMPOUND_TYPE);
    final List<Template.Block> blocks = new ArrayList<>();
    for (final NbtElement element : root.getList("blocks", NbtElement.COMPOUND_TYPE)) {
      blocks.add(block((NbtCompound) element, palette));
    }
    final NbtList size = root.getList("size", NbtElement.INT_TYPE);
    return new Template(
        path, size.getInt(0), size.getInt(1), size.getInt(2), blocks, exemptions(root));
  }

  private static List<Template.Exemption> exemptions(final NbtCompound root) {
    final List<Template.Exemption> found = new ArrayList<>();
    for (final NbtElement element : root.getList(EXEMPTIONS, NbtElement.COMPOUND_TYPE)) {
      final NbtCompound tag = (NbtCompound) element;
      final NbtList pos = tag.getList("pos", NbtElement.INT_TYPE);
      final String reason = tag.getString("reason");
      if (reason.isBlank()) {
        throw new IllegalArgumentException("An audit exemption needs a reason");
      }
      found.add(
          new Template.Exemption(
              AuditRule.valueOf(tag.getString("rule")),
              pos.getInt(0),
              pos.getInt(1),
              pos.getInt(2),
              reason));
    }
    return found;
  }

  private static Template.Block block(final NbtCompound block, final NbtList palette) {
    final NbtCompound entry = palette.getCompound(block.getInt("state"));
    final NbtList pos = block.getList("pos", NbtElement.INT_TYPE);
    final String name = entry.getString("Name");
    final NbtCompound stored = entry.getCompound("Properties");
    final Map<String, String> properties = new TreeMap<>();
    stored.getKeys().forEach(key -> properties.put(key, stored.getString(key)));
    return new Template.Block(
        pos.getInt(0),
        pos.getInt(1),
        pos.getInt(2),
        name,
        Map.copyOf(properties),
        name.equals(JIGSAW) ? jigsaw(block.getCompound("nbt"), properties) : null);
  }

  private static Template.Jigsaw jigsaw(
      final NbtCompound data, final Map<String, String> properties) {
    final String[] orientation = properties.get("orientation").split("_");
    return new Template.Jigsaw(
        data.getString("name"),
        data.getString("target"),
        data.getString("pool"),
        data.getString("final_state"),
        data.getString("joint"),
        orientation[0],
        orientation[1]);
  }

  private static Map<String, List<String>> pools(final Path dataRoot) throws IOException {
    final Map<String, List<String>> pools = new HashMap<>();
    final Path folder = dataRoot.resolve("worldgen/template_pool");
    try (Stream<Path> files = Files.walk(folder)) {
      for (final Path file : files.filter(TemplateFiles::isJson).toList()) {
        final String relative = folder.relativize(file).toString().replace('\\', '/');
        pools.put(MOD + relative.replace(".json", ""), poolMembers(file));
      }
    }
    return pools;
  }

  private static boolean isJson(final Path file) {
    return file.toString().endsWith(".json");
  }

  private static List<String> poolMembers(final Path file) throws IOException {
    final List<String> members = new ArrayList<>();
    for (final var element : json(file).getAsJsonArray("elements")) {
      final JsonObject entry = element.getAsJsonObject().getAsJsonObject("element");
      members.add(entry.get("location").getAsString().replace(MOD, ""));
    }
    return members;
  }

  private static List<StructureDef> structures(final Path dataRoot) throws IOException {
    final List<StructureDef> structures = new ArrayList<>();
    try (Stream<Path> files = Files.list(dataRoot.resolve("worldgen/structure"))) {
      for (final Path file : files.filter(TemplateFiles::isJson).sorted().toList()) {
        final String name = file.getFileName().toString().replace(".json", "");
        structures.add(structure(dataRoot, name, json(file)));
      }
    }
    return structures;
  }

  private static StructureDef structure(
      final Path dataRoot, final String name, final JsonObject json) throws IOException {
    final boolean projected = json.has("project_start_to_heightmap");
    final int height = json.getAsJsonObject("start_height").get("absolute").getAsInt();
    final String vault = json.has(VAULT) ? json.get(VAULT).getAsString().replace(MOD, "") : "";
    return new StructureDef(
        name,
        json.get("start_pool").getAsString(),
        json.get("size").getAsInt(),
        projected ? OptionalInt.of(-height) : OptionalInt.empty(),
        BURY.equals(json.get("terrain_adaptation").getAsString()),
        vault,
        vault.isEmpty() ? 0 : boxes(dataRoot, vault));
  }

  private static int boxes(final Path dataRoot, final String vault) throws IOException {
    final JsonObject type = json(dataRoot.resolve("heistcraft/vault_type/" + vault + ".json"));
    return type.has(DEPOSIT_BOXES) ? type.get(DEPOSIT_BOXES).getAsInt() : 0;
  }

  private static JsonObject json(final Path file) throws IOException {
    try (Reader reader = Files.newBufferedReader(file)) {
      return JsonParser.parseReader(reader).getAsJsonObject();
    }
  }
}
