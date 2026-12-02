package it.unisalento.pas2425.bookingservice.configuration;
import com.fasterxml.jackson.databind.JavaType;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.BlockParkingEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ExchangeParkingEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ParkingDeleteNotification;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.ExchangeTokenEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.TokenAllocationEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitSagaTopicConfig {

    public static final String SAGA_TOPIC_EXCHANGE_NAME = "saga-topic-exchange";


    public static final String COMMANDS_WALLET_QUEUE = "commands-wallet";

    public static final String COMMANDS_PARKING_QUEUE = "commands-parking";

    public static final String EVENTS_BOOKING_QUEUE = "events-booking";

    // I COMANDI per Wallet inizieranno con "commands.wallet."
    public static final String COMMANDS_WALLET_ROUTING_KEY_PATTERN = "commands-wallet.#";
    // I COMANDI per Parking inizieranno con "commands.parking."
    public static final String COMMANDS_PARKING_ROUTING_KEY_PATTERN = "commands-parking.#";
    // Gli EVENTI da Wallet inizieranno con "events.wallet."
    public static final String EVENTS_WALLET_ROUTING_KEY_PATTERN = "events-booking.wallet.#";
    // Gli EVENTI da Parking inizieranno con "events.parking."
    public static final String EVENTS_PARKING_ROUTING_KEY_PATTERN = "events-booking.parking.#";



    //da controllare se serve
    @Bean
    public SimpleRabbitListenerContainerFactory sagaListenerFactory(
            ConnectionFactory cf,
            @Qualifier("jsonSagaMessageConverter") MessageConverter conv
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(cf);
        factory.setMessageConverter(conv);
        return factory;
    }



    @Bean
    public MessageConverter jsonSagaMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        Map<String, Class<?>> idClassMapping = new HashMap<>();

        //idClassMapping.put("it.unisalento.pas2425.bookingservice.contracts.commands.wallet.AllocateTokenCommand", AllocateTokenCommand.class);
        idClassMapping.put("it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.TokenAllocationEvent", TokenAllocationEvent.class);
        idClassMapping.put("it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.ExchangeTokenEvent", ExchangeTokenEvent.class);

        idClassMapping.put("it.unisalento.pas2425.parkingservice.contracts.events.BlockParkingEvent", BlockParkingEvent.class);
        idClassMapping.put("it.unisalento.pas2425.parkingservice.contracts.events.ExchangeParkingEvent", ExchangeParkingEvent.class);
        idClassMapping.put("it.unisalento.pas2425.parkingservice.contracts.events.ParkingDeleteNotification", ParkingDeleteNotification.class);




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
    public Queue commandsWalletQueue() {
        // Definisce la coda dove il servizio Wallet ascolterà i suoi comandi
        // 'false' per durable, 'false' per exclusive, 'false' per autoDelete - tipico per code gestite
        return new Queue(COMMANDS_WALLET_QUEUE, true, false, false);
    }

    @Bean
    public Queue commandsParkingQueue() {
        return new Queue(COMMANDS_PARKING_QUEUE, true, false, false);
    }

    @Bean
    public Queue eventsBookingQueue() {
        // Definisce la coda dove il servizio Booking ascolterà tutti gli eventi Saga dai partecipanti
        return new Queue(EVENTS_BOOKING_QUEUE, true, false, false);
    }

    // Binding per instradare i COMANDI per Wallet alla coda di Wallet
    @Bean
    public Binding bindingCommandsWallet(Queue commandsWalletQueue, TopicExchange sagaTopicExchange) {
        return BindingBuilder.bind(commandsWalletQueue) // Lega questa coda...
                .to(sagaTopicExchange)     // ...a questo Exchange...
                .with(COMMANDS_WALLET_ROUTING_KEY_PATTERN); // ...usando questo pattern di routing key
    }

    // Binding per instradare i COMANDI per Parking alla coda di Parking
    @Bean
    public Binding bindingCommandsParking(Queue commandsParkingQueue, TopicExchange sagaTopicExchange) {
        return BindingBuilder.bind(commandsParkingQueue)
                .to(sagaTopicExchange)
                .with(COMMANDS_PARKING_ROUTING_KEY_PATTERN);
    }


    @Bean
    public Binding bindingEventsWallet(Queue eventsBookingQueue, TopicExchange sagaTopicExchange) {
        return BindingBuilder.bind(eventsBookingQueue)
                .to(sagaTopicExchange)
                .with(EVENTS_WALLET_ROUTING_KEY_PATTERN);
    }

    @Bean
    public Binding bindingEventsParking(Queue eventsBookingQueue, TopicExchange sagaTopicExchange) {
        return BindingBuilder.bind(eventsBookingQueue)
                .to(sagaTopicExchange)
                .with(EVENTS_PARKING_ROUTING_KEY_PATTERN);
    }


}