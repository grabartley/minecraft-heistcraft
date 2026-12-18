package com.grahambartley.heistcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.block.StructureBlock;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InterfaceMethodNamesRuleTest {

  private static final String MOD_PACKAGE = "com.grahambartley.heistcraft.";
  private static final String MIXIN_PACKAGE = MOD_PACKAGE + "mixin.";
  private static final String MINECRAFT_PACKAGE = "net.minecraft.";
  private static final String CLASS_SUFFIX = ".class";

  interface ClashingFixture {
    BlockSetType getBlockSetType();
  }

  interface PrivateNameFixture {
    void playOpenCloseSound(Entity entity, World world, BlockPos pos, boolean open);
  }

  abstract static class PrivateNameFixtureDoor extends DoorBlock implements PrivateNameFixture {
    PrivateNameFixtureDoor() {
      super(BlockSetType.OAK, null);
    }
  }

  abstract static class ClashingFixtureDoor extends DoorBlock implements ClashingFixture {
    ClashingFixtureDoor() {
      super(BlockSetType.OAK, null);
    }
  }

  @Test
  @DisplayName("The rule catches a mod interface method that a Minecraft superclass satisfies")
  void catchesAClashWithAMinecraftSuperclass() {
    final List<String> clashes = clashesOf(ClashingFixtureDoor.class);

    assertEquals(1, clashes.size(), String.join("\n", clashes));
    assertTrue(
        clashes.getFirst().contains("ClashingFixture.getBlockSetType()"), clashes.getFirst());
  }

  @Test
  @DisplayName("The rule ignores a private Minecraft method, which no implementor inherits")
  void ignoresPrivateMinecraftMethods() {
    assertEquals(List.of(), clashesOf(PrivateNameFixtureDoor.class));
  }

  @Test
  @DisplayName("The rule ignores a mod interface whose implementors extend no Minecraft class")
  void ignoresImplementorsOutsideMinecraft() {
    final class ModOnly implements ClashingFixture {
      @Override
      public BlockSetType getBlockSetType() {
        return BlockSetType.OAK;
      }
    }

    assertEquals(List.of(), clashesOf(ModOnly.class));
  }

  @Test
  @DisplayName("No mod interface declares a method that Minecraft renames under its implementors")
  void noModInterfaceSharesAMinecraftMethodSignature() throws IOException, URISyntaxException {
    final Set<String> clashes = new TreeSet<>();
    for (final Class<?> type : modClasses()) {
      clashes.addAll(clashesOf(type));
    }

    assertEquals(Set.of(), clashes, String.join("\n", clashes));
  }

  private static List<Class<?>> modClasses() throws IOException, URISyntaxException {
    final List<Class<?>> classes = new ArrayList<>();
    for (final Path root : List.of(rootOf(StructureBlock.class), rootOf(HeistCraftClient.class))) {
      try (Stream<Path> files = Files.walk(root)) {
        for (final String name :
            files
                .filter(file -> file.toString().endsWith(CLASS_SUFFIX))
                .map(file -> binaryName(root, file))
                .filter(name -> !name.startsWith(MIXIN_PACKAGE))
                .toList()) {
          classes.add(load(name));
        }
      }
    }
    return classes;
  }

  private static Path rootOf(final Class<?> type) throws URISyntaxException {
    return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
  }

  private static String binaryName(final Path root, final Path file) {
    final String relative = root.relativize(file).toString();
    return relative
        .substring(0, relative.length() - CLASS_SUFFIX.length())
        .replace(file.getFileSystem().getSeparator(), ".");
  }

  private static Class<?> load(final String name) {
    try {
      return Class.forName(name, false, InterfaceMethodNamesRuleTest.class.getClassLoader());
    } catch (final ClassNotFoundException e) {
      throw new IllegalStateException("Could not load " + name, e);
    }
  }

  private static List<String> clashesOf(final Class<?> type) {
    final List<Class<?>> minecraftAncestors = minecraftAncestors(type);
    if (minecraftAncestors.isEmpty()) {
      return List.of();
    }
    final List<String> clashes = new ArrayList<>();
    for (final Class<?> modInterface : modInterfaces(type)) {
      for (final Method method : modInterface.getDeclaredMethods()) {
        if (Modifier.isStatic(method.getModifiers())
            || Modifier.isPrivate(method.getModifiers())
            || method.isSynthetic()
            || overridesMinecraft(modInterface, method)) {
          continue;
        }
        for (final Class<?> ancestor : minecraftAncestors) {
          if (declares(ancestor, method, type)) {
            clashes.add(
                "%s implements %s.%s, which %s also declares. Loom renames the Minecraft method in the built jar, so %s no longer implements the interface method. In production, calls through %s throw AbstractMethodError, or run the interface's default body instead. Rename the interface method to a name Minecraft does not use."
                    .formatted(
                        type.getName(),
                        modInterface.getName(),
                        signature(method),
                        ancestor.getName(),
                        type.getSimpleName(),
                        modInterface.getSimpleName()));
          }
        }
      }
    }
    return clashes;
  }

  private static boolean overridesMinecraft(final Class<?> modInterface, final Method method) {
    return minecraftAncestors(modInterface).stream()
        .anyMatch(ancestor -> declares(ancestor, method, modInterface));
  }

  private static List<Class<?>> minecraftAncestors(final Class<?> type) {
    return hierarchy(type).stream()
        .filter(ancestor -> ancestor.getName().startsWith(MINECRAFT_PACKAGE))
        .toList();
  }

  private static List<Class<?>> modInterfaces(final Class<?> type) {
    return hierarchy(type).stream()
        .filter(Class::isInterface)
        .filter(ancestor -> ancestor.getName().startsWith(MOD_PACKAGE))
        .toList();
  }

  private static Set<Class<?>> hierarchy(final Class<?> type) {
    final Set<Class<?>> seen = new LinkedHashSet<>();
    final Deque<Class<?>> pending = new ArrayDeque<>();
    pending.add(type);
    while (!pending.isEmpty()) {
      final Class<?> next = pending.removeFirst();
      if (!seen.add(next)) {
        continue;
      }
      if (next.getSuperclass() != null) {
        pending.add(next.getSuperclass());
      }
      pending.addAll(Arrays.asList(next.getInterfaces()));
    }
    seen.remove(type);
    return seen;
  }

  private static boolean declares(
      final Class<?> ancestor, final Method method, final Class<?> implementor) {
    return Arrays.stream(ancestor.getDeclaredMethods())
        .filter(candidate -> !Modifier.isStatic(candidate.getModifiers()))
        .filter(candidate -> inheritable(candidate, implementor))
        .anyMatch(
            candidate ->
                candidate.getName().equals(method.getName())
                    && Arrays.equals(candidate.getParameterTypes(), method.getParameterTypes()));
  }

  private static boolean inheritable(final Method candidate, final Class<?> implementor) {
    final int modifiers = candidate.getModifiers();
    if (Modifier.isPrivate(modifiers)) {
      return false;
    }
    return Modifier.isPublic(modifiers)
        || Modifier.isProtected(modifiers)
        || candidate.getDeclaringClass().getPackageName().equals(implementor.getPackageName());
  }

  private static String signature(final Method method) {
    return method.getName()
        + Arrays.stream(method.getParameterTypes())
            .map(Class::getSimpleName)
            .reduce((left, right) -> left + ", " + right)
            .map(parameters -> "(" + parameters + ")")
            .orElse("()");
  }
}
