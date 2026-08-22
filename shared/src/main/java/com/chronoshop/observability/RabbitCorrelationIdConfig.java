package com.chronoshop.observability;

import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(name = "org.springframework.amqp.rabbit.core.RabbitTemplate")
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
