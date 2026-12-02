package it.unisalento.pas2425.bookingservice.components;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.unisalento.pas2425.bookingservice.configuration.RabbitSagaTopicConfig;
import it.unisalento.pas2425.bookingservice.contracts.commands.parking.ExchangeParkingCommand;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.BlockParkingEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ExchangeParkingEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ParkingDeleteNotification;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.ExchangeTokenEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.TokenAllocationEvent;
import it.unisalento.pas2425.bookingservice.domain.SagaState;
import it.unisalento.pas2425.bookingservice.domain.SagaStatus;
import it.unisalento.pas2425.bookingservice.repositories.SagaStateRepository;
import it.unisalento.pas2425.bookingservice.service.BookingService;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

@Component
@RabbitListener(queues = {
        RabbitSagaTopicConfig.EVENTS_BOOKING_QUEUE,

}, containerFactory = "sagaListenerFactory")
public class MessageListener {

    private final BookingService bookingService;
    private final SagaStateRepository sagaStateRepository;

    public MessageListener(BookingService bookingService, SagaStateRepository sagaStateRepository) {
        this.bookingService = bookingService;
        this.sagaStateRepository = sagaStateRepository;
    }


    @RabbitHandler
    public void handleAllocationTokenEvent(TokenAllocationEvent event) throws JsonProcessingException {
        bookingService.manageTokenAllocationEvent(event);
    }

    @RabbitHandler
    public void handleBlockParkingEvent(BlockParkingEvent event) throws JsonProcessingException {
        System.out.println("ricevuto messaggio con l'evento del blockParking");
        System.out.println("codice ottenuto:"+event.getStatusCode());


        bookingService.manageBlockParkingEvent(event);
    }

    @RabbitHandler
    public void handleExchangeParkingEvent(ExchangeParkingEvent event){
        bookingService.manageExchangeParkingEvent(event);
    }

    @RabbitHandler
    public void handleExchangeTokenEvent(ExchangeTokenEvent event){
        bookingService.manageExchangeTokenEvent(event);
    }



    @RabbitHandler
    public void handleParkingDeletion(ParkingDeleteNotification deleteNotification){
        bookingService.manageParkingDeletion(deleteNotification);
    }
}






