package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.HeistCraftClient;
import com.grahambartley.heistcraft.client.config.ClientSettings;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.grahambartley.heistcraft.config.option.ServerConfigOptions;
import com.grahambartley.heistcraft.network.ConfigEditPayload;
import com.grahambartley.shared.gore.client.api.GoreOptions;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.gui.widget.ThreePartsLayoutWidget;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

public final class HeistCraftConfigScreen extends Screen {

  public static final String TITLE_KEY = "heistcraft.config.title";
  public static final String RESET_KEY = "heistcraft.config.reset";
  public static final String SAVE_FAILED_KEY = "heistcraft.config.save.failed";
  public static final String DONE_KEY = "gui.done";
  public static final String CANCEL_KEY = "gui.cancel";

  private static final int HEADER_HEIGHT = 33;
  private static final int NOTICE_HEADER_HEIGHT = 48;
  private static final int BUTTON_WIDTH = 100;
  private static final int BUTTON_HEIGHT = 20;
  private static final int FOOTER_SPACING = 8;
  private static final int HEADER_SPACING = 4;
  private static final int FOOTER_HEIGHT = 52;
  private static final int FOOTER_ROW_SPACING = 6;
  private static final int PROBLEM_LINE_HEIGHT = 9;

  @Nullable private final Screen parent;
  private final ConfigDraft<ClientSettings> clientDraft;

  private ServerConfigAccess access;
  @Nullable private ThreePartsLayoutWidget layout;
  private ConfigDraft<HeistCraftConfig> serverDraft;
  @Nullable private ConfigOptionListWidget list;
  @Nullable private ButtonWidget done;
  @Nullable private TextWidget problemLine;

  public HeistCraftConfigScreen(
      @Nullable final Screen parent,
      final ServerConfigAccess access,
      final HeistCraftConfig serverConfig,
      final ClientSettings clientSettings) {
    super(Text.translatable(TITLE_KEY));
    this.parent = parent;
    this.access = access;
    this.serverDraft = new ConfigDraft<>(serverConfig);
    this.clientDraft = new ConfigDraft<>(clientSettings);
  }

  public static HeistCraftConfigScreen create(@Nullable final Screen parent) {
    return new HeistCraftConfigScreen(
        parent,
        ServerConfigAccess.of(MinecraftClient.getInstance()),
        HeistCraftClient.serverConfig().get(),
        new ClientSettings(HeistCraftClient.clientState().get(), GoreOptions.level()));
  }

  @Nullable
  public Screen parent() {
    return parent;
  }

  @Override
  protected void init() {
    layout = new ThreePartsLayoutWidget(this);
    layout.setHeaderHeight(access.messageKey().isEmpty() ? HEADER_HEIGHT : NOTICE_HEADER_HEIGHT);
    layout.addHeader(buildHeader());

    list =
        layout.addBody(
            new ConfigOptionListWidget(
                client, width, layout.getContentHeight(), layout.getHeaderHeight()));
    if (access.showsServer()) {
      for (final ConfigSection<HeistCraftConfig> section : ServerConfigOptions.sections()) {
        list.addSection(section, serverDraft, access.editable());
      }
    }
    list.addSection(ClientOptions.section(), clientDraft, true);

    layout.setFooterHeight(FOOTER_HEIGHT);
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
    final DirectionalLayoutWidget buttons =
        DirectionalLayoutWidget.horizontal().spacing(FOOTER_SPACING);
    buttons.add(button(Text.translatable(RESET_KEY), this::resetToDefaults));
    buttons.add(button(Text.translatable(CANCEL_KEY), this::close));
    done = buttons.add(button(Text.translatable(DONE_KEY), this::saveAndClose));

    final DirectionalLayoutWidget footer =
        DirectionalLayoutWidget.vertical().spacing(FOOTER_ROW_SPACING);
    footer.getMainPositioner().alignHorizontalCenter();
    problemLine =
        footer.add(
            new TextWidget(width, PROBLEM_LINE_HEIGHT, Text.empty(), textRenderer)
                .setTextColor(ConfigRowText.PROBLEM_COLOUR));
    footer.add(buttons);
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
    final HeistCraftConfig latestConfig = HeistCraftClient.serverConfig().get();
    if (latestAccess != access || serverDraft.isStaleAgainst(latestConfig)) {
      access = latestAccess;
      serverDraft = new ConfigDraft<>(latestConfig);
      clearAndInit();
      return;
    }
    refreshDone();
  }

  private Optional<Text> problem() {
    return serverDraft.firstProblem().or(clientDraft::firstProblem);
  }

  private void refreshDone() {
    final Optional<Text> problem = problem();
    if (done != null) {
      done.active = problem.isEmpty();
    }
    if (problemLine != null) {
      problemLine.setMessage(problem.orElse(Text.empty()));
    }
  }

  private void resetToDefaults() {
    if (access.editable()) {
      serverDraft.reset(HeistCraftConfig.DEFAULT, ServerConfigOptions.all());
    }
    clientDraft.reset(ClientSettings.DEFAULT, ClientOptions.options());
    clearAndInit();
  }

  private void saveAndClose() {
    if (problem().isPresent()) {
      return;
    }
    if (access.editable() && serverDraft.isDirty()) {
      ClientPlayNetworking.send(new ConfigEditPayload(serverDraft.changes()));
    }
    if (clientDraft.isDirty() && !saved(clientDraft.current()) && client != null) {
      SystemToast.show(
          client.getToastManager(),
          SystemToast.Type.PERIODIC_NOTIFICATION,
          title,
          Text.translatable(SAVE_FAILED_KEY));
    }
    close();
  }

  private static boolean saved(final ClientSettings settings) {
    if (settings.goreLevel() != GoreOptions.level()) {
      GoreOptions.set(settings.goreLevel());
    }
    return HeistCraftClient.clientState().update(state -> settings.state());
  }

  @Override
  protected void initTabNavigation() {
    if (layout == null) {
      return;
    }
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
