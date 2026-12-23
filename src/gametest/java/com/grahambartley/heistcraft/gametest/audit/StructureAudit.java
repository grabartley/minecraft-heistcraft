package com.grahambartley.heistcraft.gametest.audit;

import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.IntStream;
import net.minecraft.util.Identifier;

public final class StructureAudit {

  private static final String SHOP_FOLDER = "village/";

  private StructureAudit() {}

  private record Audited(List<AuditFault> faults, Set<String> excused) {

    static Audited of(final AuditSite site) {
      return new Audited(List.copyOf(site.faults()), Set.copyOf(site.excused()));
    }
  }

  public static void walkRules(final AuditSite site) {
    ReachRule.check(site);
    MobReachRule.check(site);
    WayOutRule.check(site);
    WayInRule.check(site);
    StairRule.check(site);
    DoorRule.check(site);
    BarrierRule.check(site);
    BellRule.check(site);
  }

  public static void shapeRules(final AuditSite site) {
    SupportRule.check(site);
    EnclosureRule.check(site);
  }

  public static List<AuditFault> run(final TemplateLibrary library, final CellSource cells) {
    final JigsawAssembler assembler = new JigsawAssembler(library);
    final LayoutSites sites = new LayoutSites(cells);
    final List<Layout> layouts = layouts(library, assembler);
    final Map<String, AuditFault> faults = new TreeMap<>();
    final Set<String> excused = new HashSet<>();
    for (final Audited site :
        layouts.parallelStream().map(layout -> Audited.of(audited(sites, layout))).toList()) {
      site.faults().forEach(fault -> faults.putIfAbsent(fault.key(), fault));
      excused.addAll(site.excused());
    }
    unplaced(library, layouts).forEach(fault -> faults.putIfAbsent(fault.key(), fault));
    stale(library, excused).forEach(fault -> faults.putIfAbsent(fault.line(), fault));
    return new ArrayList<>(faults.values());
  }

  private static AuditSite audited(final LayoutSites sites, final Layout layout) {
    final AuditSite site = sites.site(layout);
    walkRules(site);
    shapeRules(site);
    return site;
  }

  static List<AuditFault> stale(final TemplateLibrary library, final Set<String> excused) {
    final List<AuditFault> stale = new ArrayList<>();
    for (final Template template : library.templates().values()) {
      for (final Template.Exemption exemption : template.exemptions()) {
        if (!excused.contains(exemption.excuses(template.path()))) {
          stale.add(
              new AuditFault(
                  AuditRule.STALE_EXEMPTION,
                  template.path(),
                  exemption.x(),
                  exemption.y(),
                  exemption.z(),
                  exemption.rule() + " never fires here: " + exemption.reason()));
        }
      }
    }
    return stale;
  }

  private static List<Layout> layouts(
      final TemplateLibrary library, final JigsawAssembler assembler) {
    final Map<String, Layout> layouts = new LinkedHashMap<>();
    for (final StructureDef structure : library.structures()) {
      for (final Template start : library.pool(structure.startPool())) {
        final Layout first = assembler.assemble(structure, start, 0);
        IntStream.range(0, widestPool(library, first))
            .mapToObj(pick -> assembler.assemble(structure, start, pick))
            .forEach(layout -> layouts.putIfAbsent(signature(layout), layout));
      }
    }
    final List<Layout> rolled = new RolledLayouts(library).of(List.copyOf(layouts.values()));
    final List<Layout> all = new ArrayList<>(rolled);
    library.templates().values().stream()
        .filter(template -> template.path().startsWith(SHOP_FOLDER))
        .map(StructureAudit::shopAlone)
        .forEach(all::add);
    return all;
  }

  private static Layout shopAlone(final Template template) {
    final StructureDef alone =
        new StructureDef(
            template.path(), template.path(), 0, OptionalInt.of(streetLevel(template)), false);
    return new Layout(
        template.path(), alone, List.of(new PlacedPiece(template, 0, 0, 0, 0)), List.of());
  }

  private static int streetLevel(final Template template) {
    return template.jigsaws().stream().mapToInt(Template.Block::y).min().orElse(0);
  }

  private static int widestPool(final TemplateLibrary library, final Layout layout) {
    return layout.pieces().stream()
        .flatMap(piece -> piece.template().jigsaws().stream())
        .map(jigsaw -> jigsaw.jigsaw().pool())
        .filter(pool -> !InteriorPlans.isRoomPath(Identifier.of(pool).getPath()))
        .mapToInt(pool -> library.pool(pool).size())
        .max()
        .orElse(1);
  }

  private static String signature(final Layout layout) {
    final StringBuilder text = new StringBuilder(layout.structure().name());
    for (final PlacedPiece piece : layout.pieces()) {
      text.append('|').append(piece.template().path()).append('@').append(piece.turns());
      text.append(',').append(piece.originX()).append(',').append(piece.originY());
      text.append(',').append(piece.originZ());
    }
    return text.toString();
  }

  private static List<AuditFault> unplaced(
      final TemplateLibrary library, final List<Layout> layouts) {
    final TreeSet<String> never = new TreeSet<>(library.templates().keySet());
    layouts.forEach(
        layout -> layout.pieces().forEach(piece -> never.remove(piece.template().path())));
    return never.stream()
        .filter(path -> path.startsWith("vault/") || InteriorPlans.isRoomPath(path))
        .map(
            path ->
                new AuditFault(
                    AuditRule.ASSEMBLY, path, 0, 0, 0, "no layout ever places this template"))
        .toList();
  }
}
