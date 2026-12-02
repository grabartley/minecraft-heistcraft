package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.frame.RefusalReason;

public sealed interface HatchDetection {

  record Detected(HatchOpening opening) implements HatchDetection {}

  record Refused(RefusalReason reason) implements HatchDetection {}
}
