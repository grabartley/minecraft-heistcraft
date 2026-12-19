package com.grahambartley.heistcraft.tools.structures.world;

import com.grahambartley.heistcraft.tools.common.JsonWriter;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import com.grahambartley.heistcraft.tools.structures.template.TemplateSaver;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Pools {

  private record Element(Template template, int weight, String processors, String projection) {}

  private final Map<String, List<Element>> pools = new LinkedHashMap<>();
  private final List<Template> templates = new ArrayList<>();

  public void add(final String pool, final Template template) {
    add(pool, template, 1);
  }

  public void add(final String pool, final Template template, final int weight) {
    add(pool, template, weight, Template.EMPTY_POOL);
  }

  public void add(
      final String pool, final Template template, final int weight, final String processors) {
    add(pool, template, weight, processors, "rigid");
  }

  public void add(
      final String pool,
      final Template template,
      final int weight,
      final String processors,
      final String projection) {
    template.processors(processors);
    template.projection(projection);
    pools
        .computeIfAbsent(pool, key -> new ArrayList<>())
        .add(new Element(template, weight, processors, projection));
    if (templates.stream().noneMatch(known -> known == template)) {
      templates.add(template);
    }
  }

  public List<Template> templates() {
    return List.copyOf(templates);
  }

  public void write(final OutputTree out, final Set<String> loreKeys) {
    final Map<String, List<Template>> rooms = new LinkedHashMap<>();
    pools.forEach(
        (pool, elements) -> rooms.put(pool, elements.stream().map(Element::template).toList()));
    RoomSocket.check(rooms);
    pools.forEach(
        (pool, elements) -> out.json(poolFile(pool), JsonWriter.indented(poolJson(elements))));
    for (final Template template : templates) {
      TemplateSaver.save(template, out);
      loreKeys.addAll(template.loreKeys());
    }
  }

  private static String poolFile(final String pool) {
    return "worldgen/template_pool/" + pool.split(":")[1] + ".json";
  }

  private static Map<String, Object> poolJson(final List<Element> elements) {
    final List<Object> entries = new ArrayList<>();
    for (final Element element : elements) {
      final Map<String, Object> inner = new LinkedHashMap<>();
      inner.put("element_type", "minecraft:single_pool_element");
      inner.put("location", "heistcraft:" + element.template().path());
      inner.put("processors", element.processors());
      inner.put("projection", element.projection());
      final Map<String, Object> entry = new LinkedHashMap<>();
      entry.put("weight", element.weight());
      entry.put("element", inner);
      entries.add(entry);
    }
    final Map<String, Object> json = new LinkedHashMap<>();
    json.put("fallback", "minecraft:empty");
    json.put("elements", entries);
    return json;
  }
}
