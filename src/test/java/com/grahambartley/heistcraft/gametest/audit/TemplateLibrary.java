package com.grahambartley.heistcraft.gametest.audit;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public record TemplateLibrary(
    Map<String, Template> templates,
    Map<String, List<String>> pools,
    List<StructureDef> structures) {

  public Optional<Template> template(final String path) {
    return Optional.ofNullable(templates.get(path));
  }

  public List<Template> pool(final String pool) {
    return pools.getOrDefault(pool, List.of()).stream()
        .map(templates::get)
        .filter(Objects::nonNull)
        .toList();
  }
}
