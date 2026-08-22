package com.chronoshop.observability;

import org.slf4j.MDC;

public final class CorrelationIdSupport {

  private CorrelationIdSupport() {}

  public static void withCorrelationId(String correlationId, Runnable action) {
    boolean set = correlationId != null && !correlationId.isBlank();
    if (set) {
      MDC.put(CorrelationIdFilter.MDC_KEY, correlationId);
    }
    try {
      action.run();
    } finally {
      if (set) {
        MDC.remove(CorrelationIdFilter.MDC_KEY);
      }
    }
  }
}
