package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.GunPart;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithScreenHandler;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithTab;
import com.grahambartley.heistcraft.gunsmith.menu.ModSlot;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingRecipe;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class GunsmithScreen extends HandledScreen<GunsmithScreenHandler> {

  public static final int TEXT_COLOUR = 0x404040;
  public static final int MISSING_SLOT_COLOUR = 0xC0555555;
  private static final String KEY = "container.heistcraft.gunsmith_bench.";
  private static final Identifier RECIPE = Identifier.ofVanilla("container/stonecutter/recipe");
  private static final Identifier RECIPE_SELECTED =
      Identifier.ofVanilla("container/stonecutter/recipe_selected");
  private static final Identifier RECIPE_HIGHLIGHTED =
      Identifier.ofVanilla("container/stonecutter/recipe_highlighted");
  private static final Map<Integer, String> LOAD_SLOT_NAMES =
      Map.of(
          GunsmithScreenHandler.LOAD_START,
          "casing",
          GunsmithScreenHandler.LOAD_START + 1,
          "powder",
          GunsmithScreenHandler.LOAD_START + 2,
          "bullet",
          GunsmithScreenHandler.LOAD_START + 3,
          "modifier",
          GunsmithScreenHandler.MAGAZINE,
          "magazine",
          GunsmithScreenHandler.ROUNDS,
          "rounds",
          GunsmithScreenHandler.GUN,
          "gun");

  private ButtonWidget modeButton;
  private int pickerScroll;
  private int ticks;

  public GunsmithScreen(
      final GunsmithScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = GunsmithLayout.WIDTH;
    this.backgroundHeight = GunsmithLayout.HEIGHT;
    this.playerInventoryTitleY = GunsmithLayout.INVENTORY_LABEL_Y;
  }

  @Override
  protected void init() {
    super.init();
    modeButton =
        addDrawableChild(
            ButtonWidget.builder(modeText(), button -> press(GunsmithScreenHandler.MODE_BUTTON))
                .dimensions(
                    x + GunsmithLayout.MODE_BUTTON.x(),
                    y + GunsmithLayout.MODE_BUTTON.y(),
                    GunsmithLayout.MODE_WIDTH,
                    GunsmithLayout.MODE_HEIGHT)
                .tooltip(Tooltip.of(Text.translatable(KEY + "mode.tooltip")))
                .build());
    syncWidgets();
  }

  @Override
  protected void handledScreenTick() {
    super.handledScreenTick();
    ticks++;
    syncWidgets();
  }

  private void syncWidgets() {
    if (modeButton != null) {
      modeButton.visible = handler.tab() == GunsmithTab.LOAD;
      modeButton.setMessage(modeText());
    }
    pickerScroll = GunsmithPicker.clampScroll(pickerScroll, handler.matches().size());
  }

  private Text modeText() {
    return Text.translatable(KEY + "mode." + handler.mode().asString());
  }

  private void press(final int id) {
    if (client != null
        && client.interactionManager != null
        && handler.onButtonClick(client.player, id)) {
      client.interactionManager.clickButton(handler.syncId, id);
    }
  }

  @Override
  public void render(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.render(context, mouseX, mouseY, delta);
    drawTabs(context, mouseX, mouseY, true);
    drawMouseoverTooltip(context, mouseX, mouseY);
  }

  @Override
  protected void drawBackground(
      final DrawContext context, final float delta, final int mouseX, final int mouseY) {
    drawTabs(context, mouseX, mouseY, false);
    context.drawTexture(
        GunsmithTextures.background(handler.tab()),
        x,
        y,
        0,
        0,
        GunsmithLayout.WIDTH,
        GunsmithLayout.HEIGHT);
    switch (handler.tab()) {
      case ASSEMBLE -> drawPicker(context, mouseX, mouseY);
      case LOAD -> {}
      case MODIFY -> drawModify(context, delta);
    }
  }

  private void drawTabs(
      final DrawContext context, final int mouseX, final int mouseY, final boolean selected) {
    for (final GunsmithTab tab : GunsmithTab.values()) {
      if ((tab == handler.tab()) != selected) {
        continue;
      }
      final int left = x + GunsmithLayout.tabX(tab);
      final int top = y + GunsmithLayout.TAB_TOP;
      context.drawGuiTexture(
          GunsmithTextures.tab(tab.ordinal(), selected),
          left,
          top,
          GunsmithLayout.TAB_WIDTH,
          GunsmithLayout.TAB_HEIGHT);
      context.getMatrices().push();
      context.getMatrices().translate(0.0f, 0.0f, 100.0f);
      context.drawItem(tabIcon(tab), left + 5, top + 9);
      context.getMatrices().pop();
    }
    if (selected) {
      for (final GunsmithTab tab : GunsmithTab.values()) {
        if (overTab(tab, mouseX, mouseY)) {
          context.drawTooltip(
              textRenderer, Text.translatable(tab.translationKey()), mouseX, mouseY);
        }
      }
    }
  }

  private static ItemStack tabIcon(final GunsmithTab tab) {
    return switch (tab) {
      case ASSEMBLE -> new ItemStack(Gunsmithing.part(GunPart.FRAME));
      case LOAD -> new ItemStack(Gunsmithing.round(Round.PISTOL));
      case MODIFY -> new ItemStack(Gunsmithing.gun(Firearm.SERVICE_PISTOL));
    };
  }

  private boolean overTab(final GunsmithTab tab, final double mouseX, final double mouseY) {
    final int left = x + GunsmithLayout.tabX(tab);
    final int top = y + GunsmithLayout.TAB_TOP;
    return mouseX >= left
        && mouseX < left + GunsmithLayout.TAB_WIDTH
        && mouseY >= top
        && mouseY < y;
  }

  private void drawPicker(final DrawContext context, final int mouseX, final int mouseY) {
    final List<RecipeEntry<GunsmithingRecipe>> matches = handler.matches();
    if (matches.size() < 2) {
      return;
    }
    for (int row = 0; row < GunsmithLayout.PICKER_ROWS; row++) {
      final int index = pickerScroll + row;
      if (index >= matches.size()) {
        return;
      }
      final int left = x + GunsmithLayout.PICKER.x();
      final int top = y + GunsmithLayout.PICKER.y() + row * GunsmithLayout.PICKER_HEIGHT;
      final boolean over = GunsmithPicker.over(mouseX - left, mouseY - top);
      final Identifier sprite =
          index == handler.picked() ? RECIPE_SELECTED : over ? RECIPE_HIGHLIGHTED : RECIPE;
      context.drawGuiTexture(
          sprite, left, top, GunsmithLayout.PICKER_WIDTH, GunsmithLayout.PICKER_HEIGHT);
      context.drawItem(matches.get(index).value().result(), left, top + 1);
    }
  }

  private void drawModify(final DrawContext context, final float delta) {
    for (final Slot slot : handler.slots) {
      if (slot instanceof ModSlot mod && !mod.available()) {
        context.fill(x + slot.x, y + slot.y, x + slot.x + 16, y + slot.y + 16, MISSING_SLOT_COLOUR);
      }
    }
    final ItemStack gun = handler.gunStack();
    if (!gun.isEmpty()) {
      final float turn =
          MathHelper.wrapDegrees((ticks + delta) * 360.0f / GunsmithLayout.PREVIEW_TURN_TICKS);
      GunPreview.draw(context, gun, x, y, turn);
    }
  }

  @Override
  protected void drawForeground(final DrawContext context, final int mouseX, final int mouseY) {
    super.drawForeground(context, mouseX, mouseY);
    if (handler.tab() != GunsmithTab.MODIFY) {
      return;
    }
    final List<OrderedText> lines =
        textRenderer.wrapLines(Text.translatable(KEY + "hint"), GunsmithLayout.HINT_WIDTH);
    int line = 0;
    for (final OrderedText text : lines) {
      context.drawText(
          textRenderer,
          text,
          (backgroundWidth - textRenderer.getWidth(text)) / 2,
          GunsmithLayout.HINT_Y + line * (textRenderer.fontHeight + 1),
          TEXT_COLOUR,
          false);
      line++;
    }
  }

  @Override
  protected void drawMouseoverTooltip(
      final DrawContext context, final int mouseX, final int mouseY) {
    if (handler.getCursorStack().isEmpty()
        && focusedSlot != null
        && !focusedSlot.hasStack()
        && focusedSlot.isEnabled()) {
      final Text label = emptySlotLabel(focusedSlot);
      if (label != null) {
        context.drawTooltip(textRenderer, label, mouseX, mouseY);
        return;
      }
    }
    super.drawMouseoverTooltip(context, mouseX, mouseY);
  }

  private Text emptySlotLabel(final Slot slot) {
    if (slot instanceof ModSlot mod) {
      final Text name = Text.translatable(KEY + "slot." + mod.slotName());
      return mod.available() ? name : Text.translatable(KEY + "slot.missing", name);
    }
    final String name = LOAD_SLOT_NAMES.get(slot.id);
    return name == null ? null : Text.translatable(KEY + "slot." + name);
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    for (final GunsmithTab tab : GunsmithTab.values()) {
      if (overTab(tab, mouseX, mouseY)) {
        press(tab.ordinal());
        return true;
      }
    }
    if (handler.tab() == GunsmithTab.ASSEMBLE && handler.matches().size() > 1) {
      final int row =
          GunsmithPicker.row(
              mouseX - (x + GunsmithLayout.PICKER.x()), mouseY - (y + GunsmithLayout.PICKER.y()));
      if (row >= 0 && pickerScroll + row < handler.matches().size()) {
        press(GunsmithScreenHandler.PICK_BUTTON + pickerScroll + row);
        return true;
      }
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseScrolled(
      final double mouseX, final double mouseY, final double horizontal, final double vertical) {
    if (handler.tab() == GunsmithTab.ASSEMBLE
        && GunsmithPicker.row(
                mouseX - (x + GunsmithLayout.PICKER.x()), mouseY - (y + GunsmithLayout.PICKER.y()))
            >= 0) {
      pickerScroll =
          GunsmithPicker.clampScroll(
              pickerScroll - (int) Math.signum(vertical), handler.matches().size());
      return true;
    }
    return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
  }

  @Override
  protected boolean isClickOutsideBounds(
      final double mouseX, final double mouseY, final int left, final int top, final int button) {
    for (final GunsmithTab tab : GunsmithTab.values()) {
      if (overTab(tab, mouseX, mouseY)) {
        return false;
      }
    }
    return super.isClickOutsideBounds(mouseX, mouseY, left, top, button);
  }

  static Identifier id(final String path) {
    return Identifier.of(HeistCraft.MOD_ID, path);
  }
}
