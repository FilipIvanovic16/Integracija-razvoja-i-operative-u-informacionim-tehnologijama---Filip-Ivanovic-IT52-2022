package com.chronoshop.observability;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

class RabbitCorrelationIdConfigTest {

  private MessagePostProcessor capturePostProcessor() {
    RabbitTemplate template = mock(RabbitTemplate.class);
    new RabbitCorrelationIdConfig().correlationIdRabbitTemplateCustomizer().customize(template);

    ArgumentCaptor<MessagePostProcessor[]> captor =
        ArgumentCaptor.forClass(MessagePostProcessor[].class);
    verify(template).setBeforePublishPostProcessors(captor.capture());
    return captor.getValue()[0];
  }

  @Test
  void stampsMdcCorrelationIdOntoTheMessageBeforePublish() {
    MessagePostProcessor processor = capturePostProcessor();

    MDC.put(CorrelationIdFilter.MDC_KEY, "corr-42");
    try {
      Message result =
          processor.postProcessMessage(new Message(new byte[0], new MessageProperties()));
      assertThat(result.getMessageProperties().getCorrelationId()).isEqualTo("corr-42");
    } finally {
      MDC.remove(CorrelationIdFilter.MDC_KEY);
    }
  }

  @Test
  void leavesCorrelationIdUnset_whenMdcIsEmpty() {
    MessagePostProcessor processor = capturePostProcessor();

    Message result =
        processor.postProcessMessage(new Message(new byte[0], new MessageProperties()));

    assertThat(result.getMessageProperties().getCorrelationId()).isNull();
  }
}
