package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.frame.RefusalReason;

public sealed interface HatchDetection {

  record Detected(HatchOpening opening) implements HatchDetection {}

  record Refused(RefusalReason reason) implements HatchDetection {}
}
