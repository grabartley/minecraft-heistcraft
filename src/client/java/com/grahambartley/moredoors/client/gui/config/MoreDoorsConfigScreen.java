package com.grahambartley.moredoors.client.gui.config;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.client.config.ClientState;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.option.ConfigSection;
import com.grahambartley.moredoors.config.option.ServerConfigOptions;
import com.grahambartley.moredoors.network.ConfigEditPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

public final class MoreDoorsConfigScreen extends Screen {

  public static final String TITLE_KEY = "more-doors.config.title";
  public static final String RESET_KEY = "more-doors.config.reset";
  public static final String SAVE_FAILED_KEY = "more-doors.config.save.failed";
  public static final String DONE_KEY = "gui.done";
  public static final String CANCEL_KEY = "gui.cancel";

  private static final int HEADER_HEIGHT = 33;
  private static final int NOTICE_HEADER_HEIGHT = 48;
  private static final int BUTTON_WIDTH = 100;
  private static final int BUTTON_HEIGHT = 20;
  private static final int FOOTER_SPACING = 8;
  private static final int HEADER_SPACING = 4;
  private static final int PROBLEM_GAP = 10;

  @Nullable private final Screen parent;
  private final ConfigDraft<ClientState> clientDraft;
  private final ThreePartsLayoutWidget layout = new ThreePartsLayoutWidget(this);

  private ServerConfigAccess access;
  private ConfigDraft<MoreDoorsConfig> serverDraft;
  @Nullable private ConfigOptionListWidget list;
  @Nullable private ButtonWidget done;

  public MoreDoorsConfigScreen(
      @Nullable final Screen parent,
      final ServerConfigAccess access,
      final MoreDoorsConfig serverConfig,
      final ClientState clientState) {
    super(Text.translatable(TITLE_KEY));
    this.parent = parent;
    this.access = access;
    this.serverDraft = new ConfigDraft<>(serverConfig);
    this.clientDraft = new ConfigDraft<>(clientState);
  }

  public static MoreDoorsConfigScreen create(@Nullable final Screen parent) {
    return new MoreDoorsConfigScreen(
        parent,
        ServerConfigAccess.of(MinecraftClient.getInstance()),
        MoreDoorsClient.serverConfig().get(),
        MoreDoorsClient.clientState().get());
  }

  @Nullable
  public Screen parent() {
    return parent;
  }

  @Override
  protected void init() {
    layout.setHeaderHeight(access.messageKey().isEmpty() ? HEADER_HEIGHT : NOTICE_HEADER_HEIGHT);
    layout.addHeader(buildHeader());

    list =
        layout.addBody(
            new ConfigOptionListWidget(
                client, width, layout.getContentHeight(), layout.getHeaderHeight()));
    if (access.showsServer()) {
      for (final ConfigSection<MoreDoorsConfig> section : ServerConfigOptions.sections()) {
        list.addSection(section, serverDraft, access.editable());
      }
    }
    list.addSection(ClientStateOptions.section(), clientDraft, true);

    layout.addFooter(buildFooter());
    layout.forEachChild(this::addDrawableChild);
    initTabNavigation();
    refreshDone();
  }

  private DirectionalLayoutWidget buildHeader() {
    final DirectionalLayoutWidget header =
        DirectionalLayoutWidget.vertical().spacing(HEADER_SPACING);
    header.getMainPositioner().alignHorizontalCenter();
    header.add(new TextWidget(title, textRenderer));
    access
        .messageKey()
        .ifPresent(
            key ->
                header.add(
                    new TextWidget(
                        Text.translatable(key).formatted(Formatting.YELLOW), textRenderer)));
    return header;
  }

  private DirectionalLayoutWidget buildFooter() {
    final DirectionalLayoutWidget footer =
        DirectionalLayoutWidget.horizontal().spacing(FOOTER_SPACING);
    footer.add(button(Text.translatable(RESET_KEY), this::resetToDefaults));
    footer.add(button(Text.translatable(CANCEL_KEY), this::close));
    done = footer.add(button(Text.translatable(DONE_KEY), this::saveAndClose));
    return footer;
  }

  private ButtonWidget button(final Text label, final Runnable action) {
    return ButtonWidget.builder(label, ignored -> action.run())
        .size(BUTTON_WIDTH, BUTTON_HEIGHT)
        .build();
  }

  @Override
  public void tick() {
    final ServerConfigAccess latestAccess = ServerConfigAccess.of(client);
    final MoreDoorsConfig latestConfig = MoreDoorsClient.serverConfig().get();
    final boolean accessChanged = latestAccess != access;
    final boolean configMoved =
        !serverDraft.isDirty() && !latestConfig.equals(serverDraft.original());
    if (accessChanged || configMoved) {
      access = latestAccess;
      serverDraft = new ConfigDraft<>(latestConfig);
      clearAndInit();
      return;
    }
    refreshDone();
  }

  @Override
  public void render(
      final DrawContext context, final int mouseX, final int mouseY, final float delta) {
    super.render(context, mouseX, mouseY, delta);
    problem()
        .ifPresent(
            problem ->
                context.drawCenteredTextWithShadow(
                    textRenderer,
                    problem,
                    width / 2,
                    height - layout.getFooterHeight() - PROBLEM_GAP,
                    ConfigRowText.PROBLEM_COLOUR));
  }

  private Optional<Text> problem() {
    return serverDraft.firstProblem().or(clientDraft::firstProblem);
  }

  private void refreshDone() {
    if (done != null) {
      done.active = problem().isEmpty();
    }
  }

  private void resetToDefaults() {
    if (access.editable()) {
      serverDraft.reset(MoreDoorsConfig.DEFAULT, ServerConfigOptions.all());
    }
    clientDraft.reset(ClientState.DEFAULT, ClientStateOptions.options());
    clearAndInit();
  }

  private void saveAndClose() {
    if (problem().isPresent()) {
      return;
    }
    if (clientDraft.isDirty()
        && !MoreDoorsClient.clientState().update(state -> clientDraft.current())) {
      warn();
      return;
    }
    if (access.editable() && serverDraft.isDirty()) {
      ClientPlayNetworking.send(new ConfigEditPayload(serverDraft.changes()));
    }
    close();
  }

  private void warn() {
    if (client != null && client.player != null) {
      client.player.sendMessage(Text.translatable(SAVE_FAILED_KEY), false);
    }
    close();
  }

  @Override
  protected void initTabNavigation() {
    layout.refreshPositions();
    if (list != null) {
      list.position(width, layout);
    }
  }

  @Override
  public void close() {
    if (client != null) {
      client.setScreen(parent);
    }
  }
}
