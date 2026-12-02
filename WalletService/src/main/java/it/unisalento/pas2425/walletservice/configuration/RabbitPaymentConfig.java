package it.unisalento.pas2425.walletservice.configuration;

import it.unisalento.pas2425.walletservice.configuration.AbstractRabbitConfig;
import it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentMessageDTO;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitPaymentConfig extends AbstractRabbitConfig {

    public static final String PAYMENT_COMMAND_QUEUE_NAME = "payment-command-queue";
    public static final String PAYMENT_EVENT_QUEUE_NAME = "payment-event-queue";

    @Bean
    public SimpleRabbitListenerContainerFactory paymentListenerFactory(
            ConnectionFactory cf,
            @Qualifier("jsonPaymentMessageConverter") MessageConverter conv
    ) {
        return createFactory(cf, conv);
    }

    @Bean(name = "jsonPaymentMessageConverter")
    public MessageConverter jsonPaymentMessageConverter() {
        Map<String, Class<?>> mapping = Map.of(
                "it.unisalento.pas2425.paymentservice.contracts.PaymentMessageDTO", PaymentMessageDTO.class
        );
        return createMessageConverter(mapping);
    }

    @Bean(name = "paymentRabbitTemplate")
    public RabbitTemplate paymentRabbitTemplate(
            ConnectionFactory connectionFactory,
            @Qualifier("jsonPaymentMessageConverter") MessageConverter converter
    ) {
        return createRabbitTemplate(connectionFactory, converter);
    }

    @Bean
    public Queue paymentCommandQueue() {
        return new Queue(PAYMENT_COMMAND_QUEUE_NAME, true);
    }

    @Bean
    public Queue paymentEventQueue() {
        return new Queue(PAYMENT_EVENT_QUEUE_NAME, true);
    }
}