package com.grahambartley.heistcraft.tools.structures.data;

import static com.grahambartley.heistcraft.tools.structures.data.Json.array;
import static com.grahambartley.heistcraft.tools.structures.data.Json.object;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WorldgenData {

  static final String MC = "minecraft:";
  static final String NAMESPACE = "heistcraft:";
  static final int COVER = 3;

  private final OutputTree out;

  public WorldgenData(final OutputTree out) {
    this.out = out;
  }

  void write(final String relative, final Map<String, Object> json) {
    out.json(relative + ".json", JsonWriter.indented(json) + "\n");
  }

  static Map<String, Object> optional(final String tag) {
    return object("id", tag, "required", false);
  }

  static Map<String, Object> avoid(final String otherSet, final int chunks) {
    return object("other_set", MC + otherSet, "chunk_count", chunks);
  }

  static List<Object> towns() {
    return array(avoid("villages", 10), avoid("pillager_outposts", 8));
  }

  void structure(
      final String name,
      final String vault,
      final String tag,
      final String pool,
      final String step,
      final String adapt,
      final int size,
      final int reach,
      final int height,
      final String heightmap,
      final Map<String, Object> extra) {
    final Map<String, Object> json =
        object(
            "type",
            NAMESPACE + "vault",
            "vault",
            NAMESPACE + vault,
            "biomes",
            "#" + NAMESPACE + "has_structure/" + tag,
            "step",
            step,
            "spawn_overrides",
            object("monster", object("bounding_box", "piece", "spawns", array())),
            "terrain_adaptation",
            adapt,
            "start_pool",
            NAMESPACE + pool,
            "size",
            size,
            "start_height",
            object("absolute", height),
            "max_distance_from_center",
            reach,
            "use_expansion_hack",
            false,
            "liquid_settings",
            "ignore_waterlogging");
    if (heightmap != null) {
      json.put("project_start_to_heightmap", heightmap);
    }
    json.putAll(extra);
    write("worldgen/structure/" + name, json);
  }

  void spread(
      final String name,
      final String vault,
      final List<String> members,
      final int spacing,
      final int separation,
      final int salt) {
    final List<Object> structures = new ArrayList<>();
    final List<Object> values = new ArrayList<>();
    for (final String member : members) {
      structures.add(object("structure", NAMESPACE + member, "weight", 1));
      values.add(NAMESPACE + member);
    }
    write(
        "worldgen/structure_set/" + name,
        object(
            "structures",
            structures,
            "placement",
            object(
                "type", NAMESPACE + "vault",
                "vault", NAMESPACE + vault,
                "spacing", spacing,
                "separation", separation,
                "salt", salt)));
    write("tags/worldgen/structure/" + name, object("replace", false, "values", values));
  }

  void vaultType(final String name, final Map<String, Object> facts) {
    write("heistcraft/vault_type/" + name, facts);
  }

  void biomes(final String tag, final Object... values) {
    write(
        "tags/worldgen/biome/has_structure/" + tag,
        object("replace", false, "values", array(values)));
  }

  record Rule(Map<String, Object> input, Map<String, Object> location, Map<String, Object> output) {

    Rule(final String block, final String output, final double probability) {
      this(
          object(
              "predicate_type", MC + "random_block_match",
              "block", MC + block,
              "probability", probability),
          object("predicate_type", MC + "always_true"),
          object("Name", MC + output));
    }

    static Rule waterlogged(final String block, final String facing) {
      return new Rule(
          is(block),
          is("water"),
          object(
              "Name", MC + block, "Properties", object("facing", facing, "waterlogged", "true")));
    }

    private static Map<String, Object> is(final String block) {
      return object("predicate_type", MC + "block_match", "block", MC + block);
    }
  }

  void processors(final String name, final Rule... rules) {
    final List<Object> json = new ArrayList<>();
    for (final Rule rule : rules) {
      json.add(
          object(
              "input_predicate", rule.input(),
              "location_predicate", rule.location(),
              "output_state", rule.output()));
    }
    write(
        "worldgen/processor_list/vault/" + name,
        object("processors", array(object("processor_type", MC + "rule", "rules", json))));
  }

  public void writeAll() {
    VaultPlacements.write(this);
    VaultProcessors.write(this);
  }
}
