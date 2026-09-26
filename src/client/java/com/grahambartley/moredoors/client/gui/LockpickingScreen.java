package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.lock.LockpickItem;
import com.grahambartley.moredoors.lock.PinFeel;
import com.grahambartley.moredoors.menu.LockpickingScreenHandler;
import com.grahambartley.moredoors.network.PickTensionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import org.lwjgl.glfw.GLFW;

public class LockpickingScreen extends HandledScreen<LockpickingScreenHandler> {

  public static final int NUDGE = 1;
  public static final int STRIDE = 5;

  private int reportedPosition = -1;
  private int steered = -1;
  private boolean tensioned;

  public LockpickingScreen(
      final LockpickingScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = LockpickingLayout.PANEL_WIDTH;
    this.backgroundHeight = LockpickingLayout.PANEL_HEIGHT;
  }

  @Override
  protected void init() {
    super.init();
    this.titleY = 6;
  }

  @Override
  public boolean shouldPause() {
    return false;
  }

  @Override
  protected void drawBackground(
      final DrawContext context, final float delta, final int mouseX, final int mouseY) {
    final int position = steered >= 0 ? steered : PickTrack.KEYWAY.positionAt(mouseX, x);
    tell(position);
    draw(context, LockpickingSheet.PANEL, x, y);
    draw(
        context,
        LockpickingSheet.KEYWAY,
        x + LockpickingLayout.KEYWAY_X,
        y + LockpickingLayout.KEYWAY_Y);
    drawPins(context);
    drawHold(context);
    drawWrench(context);
    draw(
        context,
        LockpickingSheet.frameFor(handler.data().metal()),
        x + LockpickingLayout.FRAME_X,
        y + LockpickingLayout.FRAME_Y);
    drawPickCondition(context);
    draw(
        context,
        LockpickingSheet.PICK,
        LockpickingLayout.pickLeft(
            PickTrack.KEYWAY.pixelFor(position, x), x, LockpickingSheet.PICK.region().width()),
        y + LockpickingLayout.PICK_Y);
  }

  @Override
  protected void drawForeground(final DrawContext context, final int mouseX, final int mouseY) {
    context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 0x404040, false);
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    if (button == 0) {
      steered = -1;
      tensioned = true;
      send(PickTrack.KEYWAY.positionAt(mouseX, x));
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
    final int step = Screen.hasShiftDown() ? STRIDE : NUDGE;
    if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_A) {
      steer(-step);
      return true;
    }
    if (keyCode == GLFW.GLFW_KEY_RIGHT || keyCode == GLFW.GLFW_KEY_D) {
      steer(step);
      return true;
    }
    if (keyCode == GLFW.GLFW_KEY_SPACE) {
      tensioned = true;
      send(position());
      return true;
    }
    return super.keyPressed(keyCode, scanCode, modifiers);
  }

  @Override
  public boolean keyReleased(final int keyCode, final int scanCode, final int modifiers) {
    if (keyCode == GLFW.GLFW_KEY_SPACE && tensioned) {
      tensioned = false;
      send(position());
      return true;
    }
    return super.keyReleased(keyCode, scanCode, modifiers);
  }

  private void steer(final int by) {
    steered = PickTrack.KEYWAY.steered(position(), by);
    send(steered);
  }

  private int position() {
    return steered >= 0 ? steered : Math.max(reportedPosition, 0);
  }

  @Override
  public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
    if (button == 0 && tensioned) {
      tensioned = false;
      send(PickTrack.KEYWAY.positionAt(mouseX, x));
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public void removed() {
    tensioned = false;
    super.removed();
  }

  private void tell(final int position) {
    if (position != reportedPosition) {
      send(position);
    }
  }

  private void send(final int position) {
    reportedPosition = position;
    ClientPlayNetworking.send(new PickTensionPayload(handler.syncId, position, tensioned));
  }

  private void drawPins(final DrawContext context) {
    for (int pin = 0; pin < handler.data().pins(); pin++) {
      final boolean set = pin < handler.pinsSet();
      final int rise =
          set ? 0 : LockpickingLayout.pinRise(pin == handler.pinsSet() ? handler.settle() : 0.0f);
      draw(
          context,
          set ? LockpickingSheet.PIN_SET : LockpickingSheet.PIN_UP,
          x + LockpickingLayout.pinX(pin),
          y + LockpickingLayout.PIN_Y - rise);
    }
  }

  private void drawHold(final DrawContext context) {
    draw(
        context,
        LockpickingSheet.TOLERANCE_TRACK,
        x + LockpickingLayout.TRACK_X,
        y + LockpickingLayout.TRACK_Y);
    final int filled = LockpickingLayout.holdWidth(handler.settle());
    if (filled > 0) {
      final SheetRegion fill = LockpickingSheet.TOLERANCE_FILL.region();
      context.drawTexture(
          LockpickingSheet.TEXTURE,
          x + LockpickingLayout.TRACK_X,
          y + LockpickingLayout.TRACK_Y,
          fill.x(),
          fill.y(),
          filled,
          fill.height());
    }
  }

  private void drawWrench(final DrawContext context) {
    final SheetRegion wrench =
        (tensioned ? LockpickingSheet.WRENCH_APPLIED : LockpickingSheet.WRENCH_SLACK).region();
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(
        x + LockpickingLayout.WRENCH_X + wrench.width() / 2.0,
        y + LockpickingLayout.WRENCH_Y + wrench.height(),
        0.0);
    matrices.multiply(
        RotationAxis.POSITIVE_Z.rotationDegrees(LockpickingLayout.wrenchTurn(feelShown())));
    matrices.translate(-wrench.width() / 2.0, -(double) wrench.height(), 0.0);
    context.drawTexture(
        LockpickingSheet.TEXTURE, 0, 0, wrench.x(), wrench.y(), wrench.width(), wrench.height());
    matrices.pop();
  }

  private void drawPickCondition(final DrawContext context) {
    final ItemStack pick = heldPick();
    if (pick.isEmpty()) {
      return;
    }
    final int left = x + LockpickingLayout.CONDITION_X;
    final int top = y + LockpickingLayout.CONDITION_Y;
    context.drawItem(pick, left, top);
    context.drawItemInSlot(this.textRenderer, pick, left, top);
  }

  private ItemStack heldPick() {
    if (this.client == null || this.client.player == null) {
      return ItemStack.EMPTY;
    }
    for (int slot = 0; slot < this.client.player.getInventory().size(); slot++) {
      final ItemStack stack = this.client.player.getInventory().getStack(slot);
      if (stack.getItem() instanceof LockpickItem) {
        return stack;
      }
    }
    return ItemStack.EMPTY;
  }

  private PinFeel feelShown() {
    return tensioned ? handler.feel() : PinFeel.COLD;
  }

  private void draw(
      final DrawContext context, final LockpickingSheet entry, final int left, final int top) {
    final SheetRegion region = entry.region();
    context.drawTexture(
        LockpickingSheet.TEXTURE,
        left,
        top,
        region.x(),
        region.y(),
        region.width(),
        region.height());
  }
}
