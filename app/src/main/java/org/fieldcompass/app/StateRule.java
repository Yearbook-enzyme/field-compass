package org.fieldcompass.app;

public interface StateRule {
    String id();
    String title();
    String reason();
    boolean matches(StateContext ctx);
    OperatingState build(StateContext ctx);
}
