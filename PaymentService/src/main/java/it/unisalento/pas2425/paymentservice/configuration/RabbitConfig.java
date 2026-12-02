package it.unisalento.pas2425.paymentservice.configuration;

import it.unisalento.pas2425.paymentservice.contracts.PaymentEventDTO;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class RabbitConfig {
    public static final String PAYMENT_COMMAND_QUEUE_NAME = "payment-command-queue";
    public static final String PAYMENT_EVENT_QUEUE_NAME = "payment-event-queue";



    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("it.unisalento.pas2425.*");
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        idClassMapping.put("it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentEventDTO", PaymentEventDTO.class);

        typeMapper.setIdClassMapping(idClassMapping);
        converter.setJavaTypeMapper( typeMapper);
        return converter ;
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