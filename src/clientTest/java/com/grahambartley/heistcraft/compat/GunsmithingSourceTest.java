package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.item.Item;
import net.minecraft.text.Text;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunsmithingSourceTest {

  private static final Item TORCH = new Item(new Item.Settings());
  private static final Item STICK = new Item(new Item.Settings());

  private static Stream<Arguments> switchedOff() {
    return Stream.of(
        Arguments.of(Set.of(), List.of("torch", "stick")),
        Arguments.of(Set.of(STICK), List.of("torch")),
        Arguments.of(Set.of(STICK, TORCH), List.of()));
  }

  @ParameterizedTest
  @MethodSource("switchedOff")
  @DisplayName("an info page is shown unless its item is switched off")
  void shown(final Set<Item> hidden, final List<String> names) {
    final GunsmithingSource source = new GunsmithingSource(() -> TORCH, List::of, () -> hidden);
    assertEquals(
        names,
        source
            .shown(
                List.of(
                    new RecipeViewerInfo("torch", TORCH, List.of(Text.literal("torch"))),
                    new RecipeViewerInfo("stick", STICK, List.of(Text.literal("stick")))))
            .stream()
            .map(RecipeViewerInfo::name)
            .toList());
  }
}
