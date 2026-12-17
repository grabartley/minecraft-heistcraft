package com.grahambartley.heistcraft.tools.structures;

import com.grahambartley.heistcraft.tools.structures.data.WorldgenData;
import com.grahambartley.heistcraft.tools.structures.decor.LoreKeys;
import com.grahambartley.heistcraft.tools.structures.files.GeneratedSync;
import com.grahambartley.heistcraft.tools.structures.files.OutputTree;
import com.grahambartley.heistcraft.tools.structures.files.ShippedDiff;
import com.grahambartley.heistcraft.tools.structures.vaults.Vault;
import com.grahambartley.heistcraft.tools.structures.vaults.bank.Bank;
import com.grahambartley.heistcraft.tools.structures.vaults.customs.CustomsHouse;
import com.grahambartley.heistcraft.tools.structures.vaults.hideout.Hideouts;
import com.grahambartley.heistcraft.tools.structures.vaults.mint.Mint;
import com.grahambartley.heistcraft.tools.structures.vaults.reserve.DeepReserve;
import com.grahambartley.heistcraft.tools.structures.vaults.treasury.BlackTreasury;
import com.grahambartley.heistcraft.tools.structures.vaults.village.LocksmithShops;
import com.grahambartley.heistcraft.tools.structures.vaults.waystation.Waystation;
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
      "usage: StructureGenerator write <data root> <lang file> <scratch folder>\n"
          + "       StructureGenerator check <data root> <lang file> <scratch folder>";
  static final List<String> OWNED_FOLDERS =
      List.of("structure", "worldgen", "tags/worldgen", "heistcraft/vault_type");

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
    if (args.length == 4 && args[0].equals("write")) {
      return write(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]));
    }
    if (args.length == 4 && args[0].equals("check")) {
      return check(Path.of(args[1]), Path.of(args[2]), Path.of(args[3]));
    }
    return List.of(USAGE);
  }

  static List<String> write(final Path root, final Path langFile, final Path scratch) {
    clean(scratch);
    final OutputTree out = new OutputTree(scratch);
    final List<String> problems = missingLore(generate(out, root), langFile);
    if (!problems.isEmpty()) {
      return problems;
    }
    final GeneratedSync.Result result =
        GeneratedSync.apply(scratch, out.written(), root, OWNED_FOLDERS);
    System.out.println(summary(out.written().size(), result));
    return List.of();
  }

  static String summary(final int generated, final GeneratedSync.Result result) {
    return "Generated "
        + generated
        + " files, rewrote "
        + result.rewritten()
        + " and deleted "
        + result.deleted()
        + ".";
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
