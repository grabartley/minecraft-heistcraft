package com.grahambartley.heistcraft.gametest;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.advancement.AdvancementDisplay;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.advancement.AdvancementFrame;
import net.minecraft.advancement.AdvancementRewards;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;

public final class AdvancementTreeGameTest implements FabricGameTest {

  private static final String BATCH = "advancement-tree";
  private static final int LONGEST_CHAIN = 3;
  private static final int FEWEST_BRANCHES = 9;
  private static final String BACKGROUND =
      "heistcraft:textures/gui/advancements/backgrounds/locksmith_blueprint.png";
  private static final Set<String> HIDDEN =
      Set.of(
          "did_you_try_the_key",
          "nothing_to_see_here",
          "snap_decision",
          "nice_try",
          "ding_dong_ditch",
          "mind_the_gap",
          "security_theatre",
          "casing_the_joint",
          "smooth_criminal",
          "loud_and_proud",
          "bank_job",
          "swim_for_it",
          "the_floor_is_lava",
          "quiet_as_a_mouse",
          "tax_evasion",
          "home_sweet_vault");

  private static List<AdvancementEntry> tab(final TestContext context) {
    final Collection<AdvancementEntry> all =
        context.getWorld().getServer().getAdvancementLoader().getAdvancements();
    return all.stream()
        .filter(entry -> entry.id().getNamespace().equals(HeistCraft.MOD_ID))
        .filter(entry -> entry.value().display().isPresent())
        .toList();
  }

  private static int stepsFromTheRoot(final TestContext context, final AdvancementEntry entry) {
    final Optional<Identifier> parent = entry.value().parent();
    return parent
        .map(
            id ->
                1
                    + stepsFromTheRoot(
                        context, AdvancementTestSupport.vanillaOrModEntry(context, id)))
        .orElse(0);
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void noChainRunsPastThreeSteps(TestContext context) {
    for (final AdvancementEntry entry : tab(context)) {
      context.assertTrue(
          stepsFromTheRoot(context, entry) <= LONGEST_CHAIN,
          entry.id() + " sits too deep in the tree");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void atLeastNineBranchesStartFromTheRoot(TestContext context) {
    final long branches =
        tab(context).stream().filter(entry -> stepsFromTheRoot(context, entry) == 1).count();
    context.assertTrue(branches >= FEWEST_BRANCHES, "Only " + branches + " branches");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void theVaultBranchHangsFromCasingTheJoint(TestContext context) {
    context.assertTrue(
        AdvancementTestSupport.entry(context, "casing_the_joint")
            .value()
            .parent()
            .orElseThrow()
            .getPath()
            .equals("root"),
        "Casing The Joint follows the root");
    for (final String path :
        List.of(
            "smooth_criminal",
            "loud_and_proud",
            "bank_job",
            "swim_for_it",
            "the_floor_is_lava",
            "quiet_as_a_mouse",
            "tax_evasion",
            "home_sweet_vault")) {
      context.assertTrue(
          AdvancementTestSupport.entry(context, path)
              .value()
              .parent()
              .orElseThrow()
              .getPath()
              .equals("casing_the_joint"),
          path + " should follow Casing The Joint");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void onlyTheSecretOnesAreHidden(TestContext context) {
    for (final AdvancementEntry entry : tab(context)) {
      final boolean hidden = entry.value().display().orElseThrow().isHidden();
      context.assertTrue(
          hidden == HIDDEN.contains(entry.id().getPath()),
          entry.id() + " should have hidden " + HIDDEN.contains(entry.id().getPath()));
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void theRootIsSilentAndCarriesTheBackground(TestContext context) {
    final AdvancementDisplay root =
        AdvancementTestSupport.entry(context, "root").value().display().orElseThrow();

    context.assertFalse(root.shouldShowToast(), "The root should show no toast");
    context.assertFalse(root.shouldAnnounceToChat(), "The root should stay out of chat");
    context.assertTrue(
        root.getBackground().orElseThrow().toString().equals(BACKGROUND),
        "The root should draw the blueprint");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void everyIconIsOneOfTheModsOwnItems(TestContext context) {
    for (final AdvancementEntry entry : tab(context)) {
      final Identifier icon =
          Registries.ITEM.getId(entry.value().display().orElseThrow().getIcon().getItem());
      context.assertTrue(
          icon.getNamespace().equals(HeistCraft.MOD_ID), entry.id() + " shows " + icon);
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void experienceIsNeverWrittenIntoTheJson(TestContext context) {
    for (final AdvancementEntry entry : tab(context)) {
      context.assertTrue(
          entry.value().rewards().equals(AdvancementRewards.NONE),
          entry.id() + " should leave its reward to the listener");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH)
  public void doorHoarderAsksForEveryStyle(TestContext context) {
    final AdvancementEntry hoarder = AdvancementTestSupport.entry(context, "door_hoarder");

    context.assertTrue(
        hoarder.value().display().orElseThrow().getFrame() == AdvancementFrame.CHALLENGE,
        "Door Hoarder should be a challenge");
    for (final RegisteredDoor door : ModDoors.doors()) {
      context.assertTrue(
          hoarder.value().criteria().containsKey(door.name()),
          "Door Hoarder never asks for " + door.name());
    }
    context.assertEquals(
        ModDoors.doors().size(),
        hoarder.value().requirements().getLength(),
        "Each style should be its own step");
    context.complete();
  }
}
