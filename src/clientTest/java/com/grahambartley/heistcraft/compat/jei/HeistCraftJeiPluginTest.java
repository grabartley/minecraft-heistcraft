package com.grahambartley.heistcraft.compat.jei;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.compat.AccessoryInfo;
import com.grahambartley.heistcraft.compat.AccessoryItems;
import com.grahambartley.heistcraft.compat.GunsmithingSource;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.compat.RecordingExampleStacks;
import com.grahambartley.heistcraft.compat.TestDoors;
import com.grahambartley.heistcraft.compat.TestDyes;
import com.grahambartley.heistcraft.compat.TestLocks;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.IExtendableCraftingRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;

@ExtendWith(MinecraftBootstrapExtension.class)
class HeistCraftJeiPluginTest {

  @BeforeAll
  static void registerLockItems() {
    TestLocks.registerUnbound();
  }

  private final Function<DyeColor, DyeItem> dyes = TestDyes.unbound();
  private static final Item BENCH = new Item(new Item.Settings());

  private final RecordingExampleStacks stacks = new RecordingExampleStacks();
  private List<GunsmithingDisplay> displays = List.of();
  private Set<Item> hidden = Set.of();

  @Test
  @DisplayName("gunsmithing recipes go to the Gunsmithing category, with the bench as its catalyst")
  void gunsmithingRecipesGoToTheirCategory() {
    final IRecipeRegistration recipes = mock(IRecipeRegistration.class);
    final IRecipeCatalystRegistration catalysts = mock(IRecipeCatalystRegistration.class);
    displays =
        List.of(
            new GunsmithingDisplay(
                Identifier.of("heistcraft", "gunsmithing/gun_frame"),
                List.of(),
                ItemStack.EMPTY,
                Optional.empty()));

    plugin(List.of()).registerRecipes(recipes);
    plugin(List.of()).registerRecipeCatalysts(catalysts);

    verify(recipes).addRecipes(GunsmithingJeiCategory.TYPE, displays);
    verify(catalysts).addRecipeCatalyst(BENCH, GunsmithingJeiCategory.TYPE);
  }

  @Test
  @DisplayName("the plugin uid is namespaced to the mod, so JEI cannot collide it with another mod")
  void pluginUidIsNamespacedToTheMod() {
    assertEquals(Identifier.of(HeistCraft.MOD_ID, "jei_plugin"), plugin(List.of()).getPluginUid());
  }

  @Test
  @DisplayName("every instance reports the same uid, so repeated JEI reloads stay stable")
  void pluginUidIsStableAcrossInstances() {
    assertSame(plugin(List.of()).getPluginUid(), plugin(List.of()).getPluginUid());
  }

  @Test
  @DisplayName("an info entry carries the shared lines rather than text written for JEI alone")
  void anInfoEntryCarriesTheSharedLines() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);
    final RegisteredDoor door = TestDoors.handOpened();
    final ArgumentCaptor<Text[]> lines = ArgumentCaptor.forClass(Text[].class);

    plugin(List.of(door)).registerRecipes(registration);

    verify(registration).addIngredientInfo(any(ItemConvertible.class), lines.capture());
    assertEquals(RecipeViewerInfo.forDoor(door).lines(), List.of(lines.getValue()));
  }

  @Test
  @DisplayName("every lock item, the keyring, the lockpick and the doorbell get an info entry")
  void everyAccessoryGetsAnInfoEntry() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);
    final List<RecipeViewerInfo> accessories =
        AccessoryInfo.forShippedItems(
            new AccessoryItems(
                new Item(new Item.Settings()),
                new Item(new Item.Settings()),
                new Item(new Item.Settings()),
                metal -> new Item(new Item.Settings())));

    plugin(List.of(), accessories).registerRecipes(registration);

    for (final RecipeViewerInfo page : accessories) {
      verify(registration).addIngredientInfo(page.item(), page.lines().toArray(Text[]::new));
    }
    verify(registration, times(accessories.size()))
        .addIngredientInfo(any(ItemConvertible.class), any(Text[].class));
  }

  @Test
  @DisplayName("a client with no doors registered yet contributes nothing rather than throwing")
  void noDoorsContributesNothing() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);

    plugin(List.of()).registerRecipes(registration);

    verifyNoInteractions(registration);
  }

  @Test
  @DisplayName("a dyeable door adds a crafting example for every dye")
  void aDyeableDoorAddsSixteenDyeingExamples() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);
    @SuppressWarnings("unchecked")
    final ArgumentCaptor<List<RecipeEntry<CraftingRecipe>>> recipes =
        ArgumentCaptor.forClass(List.class);

    final RegisteredDoor dyed = TestDoors.ofKind(DoorKind.DYED);

    plugin(List.of(dyed)).registerRecipes(registration);

    verify(registration).addRecipes(eq(RecipeTypes.CRAFTING), recipes.capture());
    assertEquals(16, recipes.getValue().size());
    final RecipeEntry<CraftingRecipe> red = recipes.getValue().get(DyeColor.RED.ordinal());
    assertEquals(Identifier.of("heistcraft", "/door_dyeing/dyed_door/red"), red.id());
    assertEquals(2, red.value().getIngredients().size());
    assertSame(stacks.dyed(dyed.item(), dyes.apply(DyeColor.RED)), red.value().getResult(null));
  }

  @Test
  @DisplayName("key copying is drawn by its own extension rather than as a blank generic recipe")
  void keyCopyingGetsItsOwnExtension() {
    final IVanillaCategoryExtensionRegistration registration =
        mock(IVanillaCategoryExtensionRegistration.class);
    final IExtendableCraftingRecipeCategory crafting =
        mock(IExtendableCraftingRecipeCategory.class);
    when(registration.getCraftingCategory()).thenReturn(crafting);

    plugin(List.of()).registerVanillaCategoryExtensions(registration);

    verify(crafting).addExtension(eq(KeyCopyingRecipe.class), any(KeyCopyingJeiExtension.class));
  }

  @Test
  @DisplayName("with guns on, nothing is taken out of the item list")
  void gunsOn() {
    final IJeiRuntime runtime = mock(IJeiRuntime.class);

    plugin(List.of()).onRuntimeAvailable(runtime);

    verifyNoInteractions(runtime);
  }

  @Test
  @DisplayName("with guns off, their items leave the item list and lose their info pages")
  void gunsOff() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);
    final IJeiRuntime runtime = mock(IJeiRuntime.class);
    final IIngredientManager ingredients = mock(IIngredientManager.class);
    when(runtime.getIngredientManager()).thenReturn(ingredients);
    final ArgumentCaptor<Collection<ItemStack>> removed = ArgumentCaptor.captor();
    final RecipeViewerInfo gun =
        new RecipeViewerInfo("gun", new Item(new Item.Settings()), List.of(Text.literal("gun")));
    final RecipeViewerInfo other =
        new RecipeViewerInfo(
            "other", new Item(new Item.Settings()), List.of(Text.literal("other")));
    hidden = Set.of(gun.item());

    final HeistCraftJeiPlugin plugin = plugin(List.of(), List.of(gun, other));
    plugin.registerRecipes(registration);
    plugin.onRuntimeAvailable(runtime);

    verify(registration).addIngredientInfo(other.item(), other.lines().toArray(Text[]::new));
    verifyNoMoreInteractions(registration);
    verify(ingredients).removeIngredientsAtRuntime(eq(VanillaTypes.ITEM_STACK), removed.capture());
    assertEquals(List.of(stacks.of(gun.item())), removed.getValue());
  }

  private HeistCraftJeiPlugin plugin(final List<RegisteredDoor> doors) {
    return plugin(doors, List.of());
  }

  private HeistCraftJeiPlugin plugin(
      final List<RegisteredDoor> doors, final List<RecipeViewerInfo> accessories) {
    return new HeistCraftJeiPlugin(
        () -> doors,
        () -> accessories,
        dyes,
        stacks,
        List::of,
        new GunsmithingSource(() -> BENCH, () -> displays, () -> hidden));
  }
}
