package com.grahambartley.moredoors.frame;

public sealed interface FrameDetection {

  record Detected(Opening opening) implements FrameDetection {}

  record Refused(RefusalReason reason) implements FrameDetection {}
}
