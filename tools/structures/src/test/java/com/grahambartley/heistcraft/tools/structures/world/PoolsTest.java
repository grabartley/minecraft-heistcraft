package com.grahambartley.heistcraft.tools.structures.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PoolsTest {

  @TempDir Path root;

  @Test
  void addSetsTheTemplatesProcessorsAndProjection() {
    final Template t = new Template("vault/x/a", 1, 1, 1);
    new Pools().add("heistcraft:vault/x/pool", t, 2, "heistcraft:vault/worn", "terrain_matching");
    assertEquals("heistcraft:vault/worn", t.processors());
    assertEquals("terrain_matching", t.projection());
  }

  @Test
  void keepsEachTemplateOnceAcrossPools() {
    final Pools pools = new Pools();
    final Template t = new Template("vault/x/a", 1, 1, 1);
    pools.add("heistcraft:vault/x/one", t);
    pools.add("heistcraft:vault/x/two", t);
    assertEquals(List.of(t), pools.templates());
  }

  @Test
  void writesEachPoolWithoutATrailingNewlineAndSavesItsTemplates() throws IOException {
    final Pools pools = new Pools();
    final Template t = new Template("vault/x/a", 1, 1, 1);
    t.set(0, 0, 0, "stone");
    t.addLoreKeys(List.of("key"));
    pools.add("heistcraft:vault/x/pool", t);
    final Set<String> lore = new LinkedHashSet<>();
    pools.write(new OutputTree(root), lore);
    assertEquals(
        "{\n  \"fallback\": \"minecraft:empty\",\n  \"elements\": [\n    {\n      \"weight\": 1,\n"
            + "      \"element\": {\n        \"element_type\": \"minecraft:single_pool_element\",\n"
            + "        \"location\": \"heistcraft:vault/x/a\",\n        \"processors\":"
            + " \"minecraft:empty\",\n        \"projection\": \"rigid\"\n      }\n    }\n  ]\n}",
        Files.readString(root.resolve("worldgen/template_pool/vault/x/pool.json")));
    assertTrue(Files.exists(root.resolve("structure/vault/x/a.nbt")));
    assertEquals(Set.of("key"), lore);
  }
}
