package com.grahambartley.heistcraft.compat.emi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.compat.AccessoryInfo;
import com.grahambartley.heistcraft.compat.AccessoryItems;
import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.GunsmithingSource;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.compat.RecordingExampleStacks;
import com.grahambartley.heistcraft.compat.TestDoors;
import com.grahambartley.heistcraft.compat.TestDyes;
import com.grahambartley.heistcraft.compat.TestLocks;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.recipe.RecipeType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;

@ExtendWith(MinecraftBootstrapExtension.class)
class HeistCraftEmiPluginTest {

  private static final Identifier LOCKPICK_PAGE = Identifier.of("heistcraft", "/info/lockpick");
  private static final Identifier KEY_COPY_ID = Identifier.of("heistcraft", "iron_key_copy");

  private static final Item BENCH = new Item(new Item.Settings());
  private static final RecipeViewerInfo GUN_PAGE =
      new RecipeViewerInfo("gun", new Item(new Item.Settings()), List.of(Text.literal("gun")));
  private static final RecipeViewerInfo OTHER_PAGE =
      new RecipeViewerInfo("other", new Item(new Item.Settings()), List.of(Text.literal("other")));

  private static RegisteredDoor dyedDoor;
  private static RecipeEntry<CraftingRecipe> keyCopying;

  private final List<RecipeViewerInfo> infoPages = new ArrayList<>();
  private final List<CraftingExample> shown = new ArrayList<>();
  private final List<GunsmithingDisplay> gunsmithingShown = new ArrayList<>();
  private final List<EmiRecipeCategory> categories = new ArrayList<>();
  private List<GunsmithingDisplay> displays = List.of();
  private Set<Item> hidden = Set.of();
  private final EmiIngredient benchStack = mock(EmiIngredient.class);
  private final List<Item> workstations = new ArrayList<>();
  private final List<Identifier> categoryIds = new ArrayList<>();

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
        List.of(Identifier.of("heistcraft", "/info/dyed_door")),
        infoPages.stream().map(RecipeViewerInfo::id).toList());
    assertEquals(16, shown.size());
    assertEquals(Identifier.of("heistcraft", "/door_dyeing/dyed_door/white"), shown.get(0).id());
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
        List.of(Identifier.of("heistcraft", "/key_copying/heistcraft/iron_key_copy")),
        shown.stream().map(CraftingExample::id).toList());
  }

  @Test
  @DisplayName("every other crafting recipe is left in EMI untouched")
  void otherCraftingRecipesAreLeftAlone() {
    final RecipeEntry<CraftingRecipe> plain =
        new RecipeEntry<>(Identifier.of("heistcraft", "iron_lock"), mock(CraftingRecipe.class));
    final EmiRegistry registry = registryWith(List.of(plain, keyCopying));

    plugin(List.of()).register(registry);

    verify(registry).removeRecipes(KEY_COPY_ID);
    verify(registry, never()).removeRecipes(plain.id());
    assertEquals(1, shown.size());
  }

  @Test
  @DisplayName("every gunsmithing recipe shows under one Gunsmithing category worked at the bench")
  void gunsmithingRecipesShareOneCategory() {
    final EmiRegistry registry = registryWith(List.of());
    displays =
        List.of(
            display(Identifier.of("heistcraft", "gunsmithing/gun_frame")),
            display(Identifier.of("heistcraft", "gunsmithing/pistol_round")));

    plugin(List.of()).register(registry);

    assertEquals(displays, gunsmithingShown);
    assertEquals(1, categories.stream().distinct().count());
    final EmiRecipeCategory category = categories.get(0);
    assertEquals(List.of(HeistCraftEmiPlugin.CATEGORY_ID), categoryIds);
    assertEquals(List.of(BENCH, BENCH), workstations);
    verify(registry).addCategory(category);
    verify(registry).addWorkstation(category, benchStack);
    verify(registry, times(2)).addRecipe(any());
  }

  @Test
  @DisplayName("with no gunsmithing recipes loaded, no empty category is added")
  void noGunsmithingRecipesAddsNoCategory() {
    final EmiRegistry registry = registryWith(List.of());

    plugin(List.of()).register(registry);

    verify(registry, never()).addCategory(any());
  }

  @Test
  @DisplayName("with guns on, nothing is taken out of the item list")
  void gunsOn() {
    final EmiRegistry registry = registryWith(List.of());

    plugin(List.of(), List.of(GUN_PAGE, OTHER_PAGE)).register(registry);

    verify(registry, never()).removeEmiStacks(ArgumentMatchers.<Predicate<EmiStack>>any());
    assertEquals(List.of(GUN_PAGE, OTHER_PAGE), infoPages);
  }

  @Test
  @DisplayName("with guns off, their items leave the item list and lose their info pages")
  void gunsOff() {
    final EmiRegistry registry = registryWith(List.of());
    hidden = Set.of(GUN_PAGE.item());

    plugin(List.of(), List.of(GUN_PAGE, OTHER_PAGE)).register(registry);

    verify(registry).removeEmiStacks(ArgumentMatchers.<Predicate<EmiStack>>any());
    assertEquals(List.of(OTHER_PAGE), infoPages);
  }

  private static GunsmithingDisplay display(final Identifier id) {
    return new GunsmithingDisplay(id, List.of(), ItemStack.EMPTY, Optional.empty());
  }

  private HeistCraftEmiPlugin plugin(final List<RegisteredDoor> doors) {
    return plugin(doors, List.of());
  }

  private HeistCraftEmiPlugin plugin(
      final List<RegisteredDoor> doors, final List<RecipeViewerInfo> accessories) {
    return new HeistCraftEmiPlugin(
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

          @Override
          public EmiRecipeCategory category(final Identifier id, final Item icon) {
            categoryIds.add(id);
            workstations.add(icon);
            return new EmiRecipeCategory(id, mock(EmiRenderable.class));
          }

          @Override
          public EmiIngredient workstation(final Item item) {
            workstations.add(item);
            return benchStack;
          }

          @Override
          public EmiRecipe gunsmithing(
              final EmiRecipeCategory category, final GunsmithingDisplay display) {
            categories.add(category);
            gunsmithingShown.add(display);
            return mock(EmiRecipe.class);
          }
        },
        List::of,
        new GunsmithingSource(() -> BENCH, () -> displays, () -> hidden));
  }

  private static EmiRegistry registryWith(final List<RecipeEntry<CraftingRecipe>> recipes) {
    final EmiRegistry registry = mock(EmiRegistry.class);
    final RecipeManager manager = mock(RecipeManager.class);
    when(registry.getRecipeManager()).thenReturn(manager);
    when(manager.listAllOfType(RecipeType.CRAFTING)).thenReturn(recipes);
    return registry;
  }
}
