package com.grahambartley.heistcraft.client.gui;

import com.grahambartley.heistcraft.client.sound.ClientSoundPlayer;
import com.grahambartley.heistcraft.lock.pick.Lockpicks;
import com.grahambartley.heistcraft.lock.pick.PickControl;
import com.grahambartley.heistcraft.lock.pick.PickFinish;
import com.grahambartley.heistcraft.menu.LockpickingScreenHandler;
import com.grahambartley.heistcraft.network.PickControlPayload;
import com.grahambartley.heistcraft.sound.ModSounds;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.lwjgl.glfw.GLFW;

public class LockpickingScreen extends HandledScreen<LockpickingScreenHandler> {

  public static final int ANGLE_STEP = 2;
  public static final int TITLE_COLOUR = 0x404040;
  public static final int HINT_COLOUR = 0xFFFFFF;
  public static final int FINISH_HOLD_TICKS = 24;

  private final PickInput input = new PickInput();
  private PickControl sent;
  private int ticks;
  private int finishedTicks;
  private int shownTurn;
  private int previousTurn;
  private int heardAngle = PickControl.RESTING.angle();
  private float heardStrain;

  public LockpickingScreen(
      final LockpickingScreenHandler handler, final PlayerInventory inventory, final Text title) {
    super(handler, inventory, title);
    this.backgroundWidth = LockpickingLayout.PANEL_WIDTH;
    this.backgroundHeight = LockpickingLayout.PANEL_HEIGHT;
    this.heardStrain = handler.strain();
  }

  @Override
  public boolean shouldPause() {
    return false;
  }

  @Override
  protected void handledScreenTick() {
    super.handledScreenTick();
    ticks++;
    previousTurn = shownTurn;
    shownTurn = handler.turn();
    send(input.follow(isPickHeld()));
    if (input.control().turning() && this.client != null && !this.client.isWindowFocused()) {
      send(input.release());
    }
    PickCues.sweep(heardAngle, input.control().angle(), ticks).ifPresent(this::play);
    PickCues.turn(previousTurn, shownTurn).ifPresent(this::play);
    PickCues.creak(heardStrain, handler.strain(), ticks).ifPresent(this::play);
    heardAngle = input.control().angle();
    heardStrain = handler.strain();
    trackFinish();
  }

  private void trackFinish() {
    if (!isFinished()) {
      if (finishedTicks > 0) {
        finishedTicks = 0;
        sent = null;
      }
      return;
    }
    if (finishedTicks++ == 0) {
      input.release();
    }
    if (handler.finish().closesTheScreen()
        && finishedTicks >= FINISH_HOLD_TICKS
        && this.client != null) {
      this.client.player.closeHandledScreen();
    }
  }

  @Override
  protected void drawBackground(
      final DrawContext context, final float delta, final int mouseX, final int mouseY) {
    draw(context, LockpickingSheet.PANEL, x, y);
    context.enableScissor(
        x + LockpickingLayout.WELL_LEFT,
        y + LockpickingLayout.WELL_TOP,
        x + LockpickingLayout.WELL_RIGHT,
        y + LockpickingLayout.WELL_BOTTOM);
    drawFace(context);
    drawPlug(context);
    drawPick(context);
    context.disableScissor();
    drawStrain(context);
    draw(
        context,
        LockpickingSheet.frameFor(handler.data().metal()),
        x + LockpickingLayout.FRAME_X,
        y + LockpickingLayout.FRAME_Y);
    drawPickCondition(context);
    PickReadout.finishBadge(handler.finish())
        .ifPresent(
            badge -> {
              final SheetRegion region = badge.region();
              draw(
                  context,
                  badge,
                  x + LockpickingLayout.LOCK_X - region.width() / 2,
                  y + LockpickingLayout.LOCK_Y - region.height() / 2);
            });
  }

  @Override
  protected void drawForeground(final DrawContext context, final int mouseX, final int mouseY) {
    context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, TITLE_COLOUR, false);
    context.drawText(
        this.textRenderer,
        Text.translatable(PickReadout.labelKey(handler.finish(), handler.isStuck())),
        LockpickingLayout.READOUT_X,
        LockpickingLayout.READOUT_Y,
        TITLE_COLOUR,
        false);
    final Text hint = Text.translatable(PickReadout.HINT_KEY);
    context.drawText(
        this.textRenderer,
        hint,
        (LockpickingLayout.PANEL_WIDTH - this.textRenderer.getWidth(hint)) / 2,
        LockpickingLayout.HINT_Y,
        HINT_COLOUR,
        true);
    drawPicksLeft(context);
  }

  private void drawPicksLeft(final DrawContext context) {
    if (this.client == null || this.client.player == null) {
      return;
    }
    final int picks = Lockpicks.countFor(this.client.player, handler.data().metal());
    if (picks == 0) {
      return;
    }
    final Text line = Text.translatable(PickReadout.picksKey(picks), picks);
    context.drawText(
        this.textRenderer,
        line,
        LockpickingLayout.PICKS_RIGHT - this.textRenderer.getWidth(line),
        LockpickingLayout.PICKS_Y,
        PickReadout.picksColour(picks),
        false);
  }

  @Override
  public void mouseMoved(final double mouseX, final double mouseY) {
    send(input.aim(LockpickingLayout.angleAt(mouseX - x, mouseY - y), isPickHeld()));
    super.mouseMoved(mouseX, mouseY);
  }

  @Override
  public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      send(input.press());
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  @Override
  public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
    if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      send(input.release());
      return true;
    }
    return super.mouseReleased(mouseX, mouseY, button);
  }

  @Override
  public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
    switch (keyCode) {
      case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> send(input.stepAngle(ANGLE_STEP, isPickHeld()));
      case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> send(input.stepAngle(-ANGLE_STEP, isPickHeld()));
      case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> send(input.press());
      default -> {
        return closesByAccident(keyCode, scanCode)
            || super.keyPressed(keyCode, scanCode, modifiers);
      }
    }
    return true;
  }

  @Override
  public boolean keyReleased(final int keyCode, final int scanCode, final int modifiers) {
    if (keyCode == GLFW.GLFW_KEY_UP || keyCode == GLFW.GLFW_KEY_W) {
      send(input.release());
      return true;
    }
    return super.keyReleased(keyCode, scanCode, modifiers);
  }

  private boolean closesByAccident(final int keyCode, final int scanCode) {
    return this.client != null && this.client.options.inventoryKey.matchesKey(keyCode, scanCode);
  }

  private boolean isPickHeld() {
    return handler.turn() > 0 || isFinished();
  }

  private boolean isFinished() {
    return handler.finish() != PickFinish.NONE;
  }

  private void send(final PickControl control) {
    if (control.equals(sent) || isFinished()) {
      return;
    }
    sent = control;
    ClientPlayNetworking.send(new PickControlPayload(handler.syncId, control));
  }

  private void play(final PickCues.Cue cue) {
    if (this.client != null) {
      ClientSoundPlayer.of(this.client).playInterface(ModSounds.pick(), cue.pitch(), cue.volume());
    }
  }

  private void drawFace(final DrawContext context) {
    final SheetRegion face = LockFaceSheet.FACE.region();
    final int tint = LockFaceSheet.tintOf(handler.data().metal());
    context.setShaderColor(
        (tint >> 16 & 0xFF) / 255.0f, (tint >> 8 & 0xFF) / 255.0f, (tint & 0xFF) / 255.0f, 1.0f);
    context.drawTexture(
        LockFaceSheet.TEXTURE,
        x + LockpickingLayout.LOCK_X - face.width() / 2,
        y + LockpickingLayout.LOCK_Y - face.height() / 2,
        face.x(),
        face.y(),
        face.width(),
        face.height());
    context.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
  }

  private void drawPlug(final DrawContext context) {
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(x + LockpickingLayout.LOCK_X, y + LockpickingLayout.LOCK_Y, 0.0);
    matrices.multiply(
        RotationAxis.POSITIVE_Z.rotationDegrees(
            MathHelper.lerp(tickProgress(), (float) previousTurn, (float) shownTurn)));
    final SheetRegion plug = LockFaceSheet.PLUG.region();
    context.drawTexture(
        LockFaceSheet.TEXTURE,
        -plug.width() / 2,
        -plug.height() / 2,
        plug.x(),
        plug.y(),
        plug.width(),
        plug.height());
    final SheetRegion wrench =
        (shownTurn > 0 ? LockpickingSheet.WRENCH_APPLIED : LockpickingSheet.WRENCH_SLACK).region();
    drawRegion(
        context,
        LockpickingSheet.TEXTURE,
        wrench,
        LockpickingLayout.WRENCH_X,
        LockpickingLayout.WRENCH_Y);
    matrices.pop();
  }

  private float tickProgress() {
    return this.client == null ? 1.0f : this.client.getRenderTickCounter().getTickDelta(false);
  }

  private void drawPick(final DrawContext context) {
    if (isFinished() && handler.finish() != PickFinish.UNLOCKED) {
      drawSnap(context);
      return;
    }
    final float shudder =
        handler.isStuck() ? LockpickingLayout.shudder(handler.strain(), ticks) : 0.0f;
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(x + LockpickingLayout.LOCK_X, y + LockpickingLayout.LOCK_Y, 0.0);
    matrices.multiply(
        RotationAxis.POSITIVE_Z.rotationDegrees(
            LockpickingLayout.pickRotation(input.control().angle(), shudder)));
    drawRegion(
        context,
        LockpickingSheet.TEXTURE,
        LockpickingSheet.PICK.region(),
        -LockpickingLayout.PICK_SEAT_X,
        -LockpickingLayout.PICK_SEAT_Y);
    matrices.pop();
  }

  private void drawSnap(final DrawContext context) {
    final float ticks = finishedTicks + tickProgress();
    final float held = LockpickingLayout.pickRotation(input.control().angle(), 0.0f);
    final MatrixStack matrices = context.getMatrices();
    matrices.push();
    matrices.translate(x + LockpickingLayout.LOCK_X, y + LockpickingLayout.LOCK_Y, 0.0);
    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(held + PickSnap.stubTurn(ticks)));
    drawRegion(
        context,
        LockpickingSheet.TEXTURE,
        LockpickingSheet.PICK_BROKEN_STUB.region(),
        -LockpickingLayout.PICK_SEAT_X,
        LockpickingLayout.BROKEN_STUB_Y - LockpickingLayout.PICK_SEAT_Y);
    matrices.pop();
    matrices.push();
    matrices.translate(
        x + LockpickingLayout.LOCK_X + PickSnap.tipAcross(ticks),
        y + LockpickingLayout.LOCK_Y + LockpickingLayout.BROKEN_TIP_Y + PickSnap.tipDrop(ticks),
        0.0);
    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(PickSnap.tipTurn(ticks)));
    final SheetRegion tip = LockpickingSheet.PICK_BROKEN_TIP.region();
    drawRegion(context, LockpickingSheet.TEXTURE, tip, -tip.width() / 2, -tip.height() / 2);
    matrices.pop();
  }

  private void drawStrain(final DrawContext context) {
    draw(
        context,
        LockpickingSheet.TOLERANCE_TRACK,
        x + LockpickingLayout.TRACK_X,
        y + LockpickingLayout.TRACK_Y);
    final int filled = LockpickingLayout.strainWidth(handler.strain());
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
    return Lockpicks.heldPick(this.client.player);
  }

  private void draw(
      final DrawContext context, final LockpickingSheet entry, final int left, final int top) {
    drawRegion(context, LockpickingSheet.TEXTURE, entry.region(), left, top);
  }

  private void drawRegion(
      final DrawContext context,
      final Identifier texture,
      final SheetRegion region,
      final int left,
      final int top) {
    context.drawTexture(
        texture, left, top, region.x(), region.y(), region.width(), region.height());
  }
}
