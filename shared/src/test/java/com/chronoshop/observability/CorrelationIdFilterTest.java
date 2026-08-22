package com.chronoshop.observability;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

  private final CorrelationIdFilter filter = new CorrelationIdFilter();

  @Test
  void reusesIncomingCorrelationId_andEchoesItInTheResponse() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(CorrelationIdFilter.HEADER, "incoming-id");
    MockHttpServletResponse response = new MockHttpServletResponse();
    String[] seenInMdc = new String[1];
    FilterChain chain = (req, res) -> seenInMdc[0] = MDC.get(CorrelationIdFilter.MDC_KEY);

    filter.doFilter(request, response, chain);

    assertThat(seenInMdc[0]).isEqualTo("incoming-id");
    assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isEqualTo("incoming-id");
    assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
  }

  @Test
  void generatesACorrelationId_whenNoneWasSent() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    MockHttpServletResponse response = new MockHttpServletResponse();
    FilterChain chain = (req, res) -> {};

    filter.doFilter(request, response, chain);

    assertThat(response.getHeader(CorrelationIdFilter.HEADER)).isNotBlank();
  }
}
