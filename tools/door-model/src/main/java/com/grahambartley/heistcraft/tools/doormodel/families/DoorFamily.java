package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Path;
import java.util.List;

public interface DoorFamily {

  int slice(Project project, Path assets);

  default List<Path> sources() {
    return List.of();
  }
}
