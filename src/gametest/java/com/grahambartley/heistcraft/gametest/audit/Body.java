package com.grahambartley.heistcraft.gametest.audit;

public record Body(String name, double width, double height) {

  public static final Body PLAYER = new Body("player", 0.6, 1.8);
  public static final Body TURNKEY = new Body("turnkey", 0.6, 1.95);
  public static final Body BELLRINGER = new Body("bellringer", 0.6, 1.95);
  public static final Body CLERK = new Body("clerk", 0.6, 1.7);
  public static final Body BAILIFF = new Body("bailiff", 0.95, 1.95);
  public static final Body AUDITOR = new Body("auditor", 1.1, 3.0);
}
