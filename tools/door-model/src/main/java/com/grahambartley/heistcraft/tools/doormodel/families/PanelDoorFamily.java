package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.slice.DoorSlicer;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Path;

public final class PanelDoorFamily implements DoorFamily {

  private final String style;
  private final double head;

  public PanelDoorFamily(final String style, final double head) {
    this.style = style;
    this.head = head;
  }

  @Override
  public int slice(final Project project, final Path assets) {
    return DoorSlicer.slice(
        style,
        project,
        assets,
        new DoorSlicer.Options(DoorSlicer.Profile.PANEL, true, false, false, head));
  }
}
