package com.apexmotors.erp.exceptions;
import java.util.logging.Logger;

public abstract class ERPBaseException extends RuntimeException {
    protected static final Logger logger = Logger.getLogger("erp_analytics");
    private final String severity;

    public ERPBaseException(String message, String severity) {
        super(message);
        this.severity = severity;
        logError(message);
    }

    public String getSeverity() { return severity; }

    private void logError(String message) {
        logger.severe(String.format("[%s] %s: %s", severity, this.getClass().getSimpleName(), message));
    }
}
