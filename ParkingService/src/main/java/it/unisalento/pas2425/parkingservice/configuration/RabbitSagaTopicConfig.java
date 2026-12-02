package it.unisalento.pas2425.parkingservice.configuration;

import it.unisalento.pas2425.parkingservice.contracts.commands.BlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.ExchangeParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.SagaCompletedCommand;
import it.unisalento.pas2425.parkingservice.contracts.events.ExchangeParkingEvent;
import it.unisalento.pas2425.parkingservice.contracts.rollback.ResetCommandParking;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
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
public class RabbitSagaTopicConfig {

    public static final String SAGA_TOPIC_EXCHANGE_NAME = "saga-topic-exchange";

    public static final String COMMANDS_PARKING_QUEUE = "commands-parking";

    public static final String COMMANDS_PARKING_ROUTING_KEY_PATTERN = "commands-parking.#";



    //da modificare tutti
    public static final String PARKING_TOKENS_ALLOCATED_ROUTING_KEY = "events-booking.parking.tokens_allocated";
    public static final String PARKING_BLOCK_TOKENS_FAILED_ROUTING_KEY = "events-booking.parking.block_tokens_failed";
    public static final String PARKING_CHARGE_FINALIZED_ROUTING_KEY = "events-booking.parking.charge_finalized";
    public static final String PARKING_CHARGE_FAILED_ROUTING_KEY = "events-booking.parking.charge_failed";
    public static final String PARKING_COMPENSATED_ROUTING_KEY = "events-booking.parking.compensated";

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("it.unisalento.pas2425.*");
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        idClassMapping.put("it.unisalento.pas2425.bookingservice.contracts.commands.parking.BlockParkingCommand", BlockParkingCommand.class);
        idClassMapping.put("it.unisalento.pas2425.bookingservice.contracts.commands.parking.ExchangeParkingCommand", ExchangeParkingCommand.class);
        idClassMapping.put("it.unisalento.pas2425.bookingservice.contracts.commands.parking.SagaCompletedCommand", SagaCompletedCommand.class);
        idClassMapping.put("it.unisalento.pas2425.bookingservice.contracts.commands.rollback.ResetCommandParking", ResetCommandParking.class);



        typeMapper.setIdClassMapping(idClassMapping);
        converter.setJavaTypeMapper( typeMapper);
        return converter ;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }



    @Bean
    public TopicExchange sagaTopicExchange() {
        return new TopicExchange(SAGA_TOPIC_EXCHANGE_NAME);
    }

    @Bean
    public Queue commandsParkingQueue() {
        return new Queue(COMMANDS_PARKING_QUEUE, true, false, false);
    }

    @Bean
    public Binding bindingCommandsParking(Queue commandsParkingQueue, TopicExchange sagaTopicExchange) {
        return BindingBuilder.bind(commandsParkingQueue)
                .to(sagaTopicExchange)
                .with(COMMANDS_PARKING_ROUTING_KEY_PATTERN);
    }
}
