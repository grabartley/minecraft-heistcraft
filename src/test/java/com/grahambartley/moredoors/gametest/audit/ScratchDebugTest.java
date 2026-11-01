package com.grahambartley.moredoors.gametest.audit;

import com.grahambartley.moredoors.vault.site.VaultFixture;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScratchDebugTest {
  @Test
  void debug() throws Exception {
    final TemplateLibrary library = TemplateFiles.library(Path.of("src/main/resources/data/more-doors"));
    final String name = System.getProperty("dbg.structure", "deep_reserve");
    final StructureDef def = library.structures().stream().filter(s -> s.name().equals(name)).findFirst().orElseThrow();
    final Template start = library.pool(def.startPool()).get(0);
    final Layout layout = new JigsawAssembler(library).assemble(def, start, 0);
    final AuditSite site = new LayoutSites(new ShapeBook()).site(layout);
    final AuditGrid alarm = SiteScenes.alarm(site);
    final Walker walker = new Walker(alarm, Body.PLAYER, Stride.WALK);
    final AuditFixture box = site.fixtures(VaultFixture.DEPOSIT_BOX).get(0);
    int[] stand = null;
    for (int dx = -2; dx <= 2 && stand == null; dx++)
      for (int dz = -2; dz <= 2; dz++)
        if ((dx != 0 || dz != 0) && walker.canStandAt(box.x() + dx, box.y(), box.z() + dz)) { stand = new int[] {box.x() + dx, box.y(), box.z() + dz}; break; }
    final WalkMap map = walker.from(stand[0], stand[1], stand[2]);
    final StringBuilder out = new StringBuilder("box " + box.x() + "," + box.y() + "," + box.z() + " stand " + java.util.Arrays.toString(stand) + "\n");
    for (final AuditFixture f : site.fixtures()) {
      out.append(f.kind()).append(' ').append(f.x()).append(',').append(f.y()).append(',').append(f.z()).append(' ').append(map.reachesNear(f.x(), f.y(), f.z(), 1, 1, 1)).append('\n');
    }
    out.append("ways ").append(site.waysIn().size()).append(' ').append(site.waysIn().stream().map(w -> java.util.Arrays.toString(w.getFirst())).toList()).append('\n');
    final int[] ys = {Integer.MAX_VALUE, Integer.MIN_VALUE};
    map.cellsStood().longStream().forEach(c -> { ys[0] = Math.min(ys[0], WalkMap.keyY(c)); ys[1] = Math.max(ys[1], WalkMap.keyY(c)); });
    out.append("y range ").append(ys[0]).append("..").append(ys[1]).append(" cells ").append(map.cells()).append('\n');
    java.nio.file.Files.writeString(Path.of("build/scratch-debug.txt"), out.toString());
  }
}
