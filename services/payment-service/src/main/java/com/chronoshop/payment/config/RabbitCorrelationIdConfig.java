package com.chronoshop.payment.config;

import com.chronoshop.observability.CorrelationIdFilter;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitCorrelationIdConfig {

  @Bean
  public RabbitTemplateCustomizer correlationIdRabbitTemplateCustomizer() {
    return template ->
        template.setBeforePublishPostProcessors(
            message -> {
              String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
              if (correlationId != null) {
                message.getMessageProperties().setCorrelationId(correlationId);
              }
              return message;
            });
  }
}
