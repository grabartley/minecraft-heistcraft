package com.grahambartley.moredoors.tools.doormodel.families;

import com.grahambartley.moredoors.tools.doormodel.slice.Project;
import java.nio.file.Path;

public interface DoorFamily {

  int slice(Project project, Path assets);
}
