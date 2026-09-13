package com.grahambartley.moredoors.compat.jei;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import com.grahambartley.moredoors.compat.TestDoors;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.item.ItemConvertible;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;

@ExtendWith(MinecraftBootstrapExtension.class)
class MoreDoorsJeiPluginTest {

  @Test
  @DisplayName("the plugin uid is namespaced to the mod, so JEI cannot collide it with another mod")
  void pluginUidIsNamespacedToTheMod() {
    assertEquals(
        Identifier.of(MoreDoors.MOD_ID, "jei_plugin"), new MoreDoorsJeiPlugin().getPluginUid());
  }

  @Test
  @DisplayName("every instance reports the same uid, so repeated JEI reloads stay stable")
  void pluginUidIsStableAcrossInstances() {
    assertSame(new MoreDoorsJeiPlugin().getPluginUid(), new MoreDoorsJeiPlugin().getPluginUid());
  }

  @Test
  @DisplayName("an info entry carries the shared lines rather than text written for JEI alone")
  void anInfoEntryCarriesTheSharedLines() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);
    final RegisteredDoor door = TestDoors.handOpened();
    final ArgumentCaptor<Text[]> lines = ArgumentCaptor.forClass(Text[].class);

    new MoreDoorsJeiPlugin(() -> List.of(door)).registerRecipes(registration);

    verify(registration).addIngredientInfo(any(ItemConvertible.class), lines.capture());
    assertEquals(RecipeViewerInfo.forDoor(door).lines(), List.of(lines.getValue()));
  }

  @Test
  @DisplayName("a client with no doors registered yet contributes nothing rather than throwing")
  void noDoorsContributesNothing() {
    final IRecipeRegistration registration = mock(IRecipeRegistration.class);

    new MoreDoorsJeiPlugin(List::of).registerRecipes(registration);

    verifyNoInteractions(registration);
  }
}
