package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class GunsmithScreen extends HandledScreen<GunsmithScreenHandler> {

  public static final Identifier BACKGROUND =
      Identifier.of(HeistCraft.MOD_ID, "textures/gui/gunsmith_bench.png");
  private static final Identifier CHOICE = Identifier.ofVanilla("container/stonecutter/recipe");
  private static final Identifier CHOICE_SELECTED =
      Identifier.ofVanilla("container/stonecutter/recipe_selected");
  private static final Identifier CHOICE_HIGHLIGHTED =
      Identifier.ofVanilla("container/stonecutter/recipe_highlighted");
  private static final Identifier SCROLLER = Identifier.ofVanilla("container/stonecutter/scroller");
  private static final Identifier SCROLLER_DISABLED =
      Identifier.ofVanilla("container/stonecutter/scroller_disabled");

  private int firstRow;
  private boolean scrolling;

  public GunsmithScreen(
      final GunsmithScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = GunsmithLayout.WIDTH;
    this.backgroundHeight = GunsmithLayout.HEIGHT;
    this.titleX = GunsmithLayout.INVENTORY_X;
    this.playerInventoryTitleY = GunsmithLayout.INVENTORY_LABEL_Y;
  }

  @Override
  public void render(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.render(context, mouseX, mouseY, delta);
    drawMouseoverTooltip(context, mouseX, mouseY);
  }

  @Override
  protected void drawBackground(
      final DrawContext context, final float delta, final int mouseX, final int mouseY) {
    context.drawTexture(BACKGROUND, x, y, 0, 0, GunsmithLayout.WIDTH, GunsmithLayout.HEIGHT);
    final List<ItemStack> choices = handler.choices();
    firstRow = ChoiceList.clampRow(firstRow, choices.size());
    context.drawGuiTexture(
        ChoiceList.hiddenRows(choices.size()) > 0 ? SCROLLER : SCROLLER_DISABLED,
        x + GunsmithLayout.SCROLLER.x(),
        y + GunsmithLayout.SCROLLER.y() + ChoiceList.scrollerOffset(firstRow, choices.size()),
        GunsmithLayout.SCROLLER_WIDTH,
        GunsmithLayout.SCROLLER_HEIGHT);
    drawChoices(context, choices, choiceAt(mouseX, mouseY));
  }

  private void drawChoices(
      final DrawContext context, final List<ItemStack> choices, final int hovered) {
    final int first = firstRow * GunsmithLayout.CHOICE_COLUMNS;
    final int end =
        Math.min(
            choices.size(), first + GunsmithLayout.CHOICE_ROWS * GunsmithLayout.CHOICE_COLUMNS);
    for (int index = first; index < end; index++) {
      final int cell = index - first;
      final int left =
          x
              + GunsmithLayout.CHOICES.x()
              + cell % GunsmithLayout.CHOICE_COLUMNS * GunsmithLayout.CHOICE_WIDTH;
      final int top =
          y
              + GunsmithLayout.CHOICES.y()
              + cell / GunsmithLayout.CHOICE_COLUMNS * GunsmithLayout.CHOICE_HEIGHT;
      context.drawGuiTexture(
          spriteFor(index, hovered),
          left,
          top,
          GunsmithLayout.CHOICE_WIDTH,
          GunsmithLayout.CHOICE_HEIGHT);
      context.drawItem(choices.get(index), left, top + 1);
      context.drawItemInSlot(textRenderer, choices.get(index), left, top + 1);
    }
  }

  private Identifier spriteFor(final int index, final int hovered) {
    if (index == handler.picked()) {
      return CHOICE_SELECTED;
    }
    return index == hovered ? CHOICE_HIGHLIGHTED : CHOICE;
  }

  private int choiceAt(final double mouseX, final double mouseY) {
    return ChoiceList.at(mouseX - x, mouseY - y, firstRow, handler.choices().size());
  }

  @Override
  protected void drawMouseoverTooltip(
      final DrawContext context, final int mouseX, final int mouseY) {
    super.drawMouseoverTooltip(context, mouseX, mouseY);
    final int choice = choiceAt(mouseX, mouseY);
    if (choice != ChoiceList.NONE && handler.getCursorStack().isEmpty()) {
      context.drawItemTooltip(textRenderer, handler.choices().get(choice), mouseX, mouseY);
    }
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    scrolling = false;
    final int choice = choiceAt(mouseX, mouseY);
    if (choice != ChoiceList.NONE && choose(choice)) {
      return true;
    }
    if (ChoiceList.overScroller(mouseX - x, mouseY - y)) {
      scrolling = true;
      firstRow = ChoiceList.rowForDrag(mouseY - y, handler.choices().size());
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  private boolean choose(final int choice) {
    if (client == null
        || client.interactionManager == null
        || !handler.onButtonClick(client.player, choice)) {
      return false;
    }
    client
        .getSoundManager()
        .play(PositionedSoundInstance.master(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0f));
    client.interactionManager.clickButton(handler.syncId, choice);
    return true;
  }

  @Override
  public boolean mouseDragged(
      final double mouseX,
      final double mouseY,
      final int button,
      final double deltaX,
      final double deltaY) {
    if (scrolling) {
      firstRow = ChoiceList.rowForDrag(mouseY - y, handler.choices().size());
      return true;
    }
    return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
  }

  @Override
  public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
    scrolling = false;
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX, final double mouseY, final double horizontal, final double vertical) {
    if (ChoiceList.overPanel(mouseX - x, mouseY - y)) {
      firstRow =
          ChoiceList.clampRow(firstRow - (int) Math.signum(vertical), handler.choices().size());
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
  }
}
