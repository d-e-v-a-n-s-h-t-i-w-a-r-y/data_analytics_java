package com.apexmotors.erp.exceptions;

public class DataSourceUnavailableError extends ERPBaseException {
    public static final int MAX_RETRIES = 3;
    
    public DataSourceUnavailableError(String source, int retriesAttempted) {
        super(String.format("Data source '%s' unavailable after %d retries. Aborting with error report.", source, retriesAttempted), "MAJOR");
        System.out.printf("\n[SOURCE UNAVAILABLE] Could not reach '%s' after %d attempts. Operation aborted.\n", source, retriesAttempted);
    }

    public static <T> T retryWithBackoff(java.util.concurrent.Callable<T> task, String source) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                return task.call();
            } catch (Exception exc) {
                long wait = (long) Math.pow(2, attempt) * 1000;
                logger.warning(String.format("Attempt %d/%d failed for '%s': %s. Retrying in %dms...", attempt, MAX_RETRIES, source, exc.getMessage(), wait));
                if (attempt < MAX_RETRIES) {
                    try { Thread.sleep(wait); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            }
        }
        throw new DataSourceUnavailableError(source, MAX_RETRIES);
    }
}
