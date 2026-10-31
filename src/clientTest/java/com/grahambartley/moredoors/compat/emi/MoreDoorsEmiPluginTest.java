package com.grahambartley.moredoors.compat.emi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.compat.AccessoryInfo;
import com.grahambartley.moredoors.compat.AccessoryItems;
import com.grahambartley.moredoors.compat.CraftingExample;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.compat.RecordingExampleStacks;
import com.grahambartley.moredoors.compat.TestDoors;
import com.grahambartley.moredoors.compat.TestDyes;
import com.grahambartley.moredoors.compat.TestLocks;
import com.grahambartley.moredoors.lock.LockMetal;
import com.grahambartley.moredoors.registry.DoorKind;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.recipe.RecipeType;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class MoreDoorsEmiPluginTest {

  private static final Identifier LOCKPICK_PAGE = Identifier.of("more-doors", "/info/lockpick");
  private static final Identifier KEY_COPY_ID = Identifier.of("more-doors", "iron_key_copy");

  private static RegisteredDoor dyedDoor;
  private static RecipeEntry<CraftingRecipe> keyCopying;

  private final List<RecipeViewerInfo> infoPages = new ArrayList<>();
  private final List<CraftingExample> shown = new ArrayList<>();

  @BeforeAll
  static void buildDoorsAndRecipes() {
    TestLocks.registerUnbound();
    dyedDoor = TestDoors.ofKind(DoorKind.DYED);
    keyCopying = new RecipeEntry<>(KEY_COPY_ID, TestLocks.copying(LockMetal.IRON));
  }

  @Test
  @DisplayName("a client with no doors and no recipes yet contributes nothing")
  void noDoorsContributesNothing() {
    final EmiRegistry registry = registryWith(List.of());

    plugin(List.of()).register(registry);

    verify(registry, never()).addRecipe(any());
    verify(registry, never()).removeRecipes(any(Identifier.class));
  }

  @Test
  @DisplayName("a dyeable door gets its info page and a crafting example for every dye")
  void aDyeableDoorGetsInfoAndSixteenDyeingExamples() {
    final EmiRegistry registry = registryWith(List.of());

    plugin(List.of(dyedDoor)).register(registry);

    verify(registry, times(17)).addRecipe(any());
    assertEquals(
        List.of(Identifier.of("more-doors", "/info/dyed_door")),
        infoPages.stream().map(RecipeViewerInfo::id).toList());
    assertEquals(16, shown.size());
    assertEquals(Identifier.of("more-doors", "/door_dyeing/dyed_door/white"), shown.get(0).id());
  }

  @Test
  @DisplayName("every lock item, the keyring, the lockpick and the doorbell get an info page")
  void everyAccessoryGetsAnInfoPage() {
    final EmiRegistry registry = registryWith(List.of());
    final List<RecipeViewerInfo> accessories =
        AccessoryInfo.forShippedItems(
            new AccessoryItems(
                new Item(new Item.Settings()),
                new Item(new Item.Settings()),
                new Item(new Item.Settings()),
                metal -> new Item(new Item.Settings())));

    plugin(List.of(), accessories).register(registry);

    verify(registry, times(accessories.size())).addRecipe(any());
    assertEquals(accessories, infoPages);
    assertTrue(infoPages.stream().anyMatch(page -> page.id().equals(LOCKPICK_PAGE)));
  }

  @Test
  @DisplayName("key copying replaces the blank generic recipe with one that shows a matching copy")
  void keyCopyingReplacesTheGenericRecipe() {
    final EmiRegistry registry = registryWith(List.of(keyCopying));

    plugin(List.of()).register(registry);

    verify(registry).removeRecipes(KEY_COPY_ID);
    assertEquals(
        List.of(Identifier.of("more-doors", "/key_copying/more-doors/iron_key_copy")),
        shown.stream().map(CraftingExample::id).toList());
  }

  @Test
  @DisplayName("every other crafting recipe is left in EMI untouched")
  void otherCraftingRecipesAreLeftAlone() {
    final RecipeEntry<CraftingRecipe> plain =
        new RecipeEntry<>(Identifier.of("more-doors", "iron_lock"), mock(CraftingRecipe.class));
    final EmiRegistry registry = registryWith(List.of(plain, keyCopying));

    plugin(List.of()).register(registry);

    verify(registry).removeRecipes(KEY_COPY_ID);
    verify(registry, never()).removeRecipes(plain.id());
    assertEquals(1, shown.size());
  }

  private MoreDoorsEmiPlugin plugin(final List<RegisteredDoor> doors) {
    return plugin(doors, List.of());
  }

  private MoreDoorsEmiPlugin plugin(
      final List<RegisteredDoor> doors, final List<RecipeViewerInfo> accessories) {
    return new MoreDoorsEmiPlugin(
        () -> doors,
        () -> accessories,
        TestDyes.unbound(),
        new RecordingExampleStacks(),
        new EmiRecipeBuilder() {
          @Override
          public EmiRecipe info(final RecipeViewerInfo info) {
            infoPages.add(info);
            return mock(EmiRecipe.class);
          }

          @Override
          public EmiRecipe crafting(final CraftingExample example) {
            shown.add(example);
            return mock(EmiRecipe.class);
          }
        },
        List::of);
  }

  private static EmiRegistry registryWith(final List<RecipeEntry<CraftingRecipe>> recipes) {
    final EmiRegistry registry = mock(EmiRegistry.class);
    final RecipeManager manager = mock(RecipeManager.class);
    when(registry.getRecipeManager()).thenReturn(manager);
    when(manager.listAllOfType(RecipeType.CRAFTING)).thenReturn(recipes);
    return registry;
  }
}
