package com.apexmotors.erp.exceptions;

public class VisualizationRenderFailureError extends ERPBaseException {
    public VisualizationRenderFailureError(String widget, String reason) {
        super(String.format("Render failure for '%s': %s. Showing placeholder.", widget, reason), "MINOR");
        System.out.printf("\n[RENDER FAILURE] Could not render '%s' — %s. A placeholder is shown. You may retry.\n", widget, reason);
    }
}
