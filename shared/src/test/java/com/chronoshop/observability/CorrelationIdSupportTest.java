package com.chronoshop.observability;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

class CorrelationIdSupportTest {

  @Test
  void putsCorrelationIdInMdcDuringAction_andClearsItAfter() {
    String[] seen = new String[1];

    CorrelationIdSupport.withCorrelationId(
        "corr-1", () -> seen[0] = MDC.get(CorrelationIdFilter.MDC_KEY));

    assertThat(seen[0]).isEqualTo("corr-1");
    assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
  }

  @Test
  void runsTheActionEvenWithoutACorrelationId() {
    boolean[] ran = new boolean[1];

    CorrelationIdSupport.withCorrelationId(null, () -> ran[0] = true);

    assertThat(ran[0]).isTrue();
  }
}
