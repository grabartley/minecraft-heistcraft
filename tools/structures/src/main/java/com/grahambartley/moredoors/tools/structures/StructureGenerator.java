package com.grahambartley.moredoors.tools.structures;

import com.grahambartley.moredoors.tools.structures.data.WorldgenData;
import com.grahambartley.moredoors.tools.structures.decor.LoreKeys;
import com.grahambartley.moredoors.tools.structures.files.OutputTree;
import com.grahambartley.moredoors.tools.structures.files.OwnedFiles;
import com.grahambartley.moredoors.tools.structures.files.ShippedDiff;
import com.grahambartley.moredoors.tools.structures.vaults.Vault;
import com.grahambartley.moredoors.tools.structures.vaults.bank.Bank;
import com.grahambartley.moredoors.tools.structures.vaults.customs.CustomsHouse;
import com.grahambartley.moredoors.tools.structures.vaults.hideout.Hideouts;
import com.grahambartley.moredoors.tools.structures.vaults.mint.Mint;
import com.grahambartley.moredoors.tools.structures.vaults.reserve.DeepReserve;
import com.grahambartley.moredoors.tools.structures.vaults.treasury.BlackTreasury;
import com.grahambartley.moredoors.tools.structures.vaults.village.LocksmithShops;
import com.grahambartley.moredoors.tools.structures.vaults.waystation.Waystation;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class StructureGenerator {

  static final String USAGE =
      "usage: StructureGenerator write <data root> <lang file>\n"
          + "       StructureGenerator check <data root> <lang file> <scratch folder>";
  static final List<String> OWNED_FOLDERS = List.of("structure", "worldgen", "tags/worldgen");

  static final List<Vault> VAULTS =
      List.of(
          new Waystation(),
          new CustomsHouse(),
          new Mint(),
          new Bank(),
          new DeepReserve(),
          new BlackTreasury());

  private StructureGenerator() {}

  public static void main(final String[] args) {
    final List<String> problems = run(args);
    problems.forEach(System.err::println);
    if (!problems.isEmpty()) {
      System.exit(1);
    }
  }

  static List<String> run(final String[] args) {
    if (args.length == 3 && args[0].equals("write")) {
      final Path root = Path.of(args[1]);
      final OutputTree out = new OutputTree(root);
      final List<String> problems = missingLore(generate(out, root), Path.of(args[2]));
      final List<String> stale = OwnedFiles.stale(root, OWNED_FOLDERS, out.written());
      OwnedFiles.delete(root, stale);
      if (problems.isEmpty()) {
        System.out.println(
            "Wrote " + out.written().size() + " generated files and deleted " + stale.size() + ".");
      }
      return problems;
    }
    if (args.length == 4 && args[0].equals("check")) {
      return check(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]));
    }
    return List.of(USAGE);
  }

  static List<String> check(final Path shipped, final Path langFile, final Path scratch) {
    clean(scratch);
    final OutputTree out = new OutputTree(scratch);
    final Set<String> loreKeys = generate(out, shipped);
    final List<String> problems =
        new ArrayList<>(ShippedDiff.differences(scratch, out.written(), shipped, OWNED_FOLDERS));
    problems.addAll(missingLore(loreKeys, langFile));
    if (problems.isEmpty()) {
      System.out.println("Generated files match what ships.");
    }
    return problems;
  }

  static Set<String> generate(final OutputTree out, final Path shipped) {
    final Set<String> loreKeys = new LinkedHashSet<>();
    new WorldgenData(out).writeAll();
    for (final Vault vault : VAULTS) {
      vault.build().write(out, loreKeys);
    }
    LocksmithShops.write(out, shipped);
    Hideouts.write(out, loreKeys);
    return loreKeys;
  }

  private static List<String> missingLore(final Set<String> loreKeys, final Path langFile) {
    final List<String> missing = LoreKeys.missing(loreKeys, langFile);
    if (missing.isEmpty()) {
      return List.of();
    }
    return List.of("lore keys missing from en_us.json: " + String.join(", ", missing));
  }

  private static void clean(final Path folder) {
    if (!Files.exists(folder)) {
      return;
    }
    try (Stream<Path> walk = Files.walk(folder)) {
      for (final Path path : walk.sorted(Comparator.reverseOrder()).toList()) {
        Files.delete(path);
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
