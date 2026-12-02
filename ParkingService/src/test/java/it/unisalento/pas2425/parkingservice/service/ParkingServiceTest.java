package it.unisalento.pas2425.parkingservice.service;

import it.unisalento.pas2425.parkingservice.contracts.commands.BlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.ExchangeParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.SagaCompletedCommand;
import it.unisalento.pas2425.parkingservice.contracts.events.BlockParkingEvent;
import it.unisalento.pas2425.parkingservice.contracts.events.ExchangeParkingEvent;
import it.unisalento.pas2425.parkingservice.contracts.rollback.ResetCommandParking;
import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.ParkingStatus;
import it.unisalento.pas2425.parkingservice.domain.ReservationAttempt;
import it.unisalento.pas2425.parkingservice.repositories.ParkingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import it.unisalento.pas2425.parkingservice.contracts.commands.BlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.events.BlockParkingEvent;
import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.ParkingStatus;
import it.unisalento.pas2425.parkingservice.domain.ReservationAttempt;
import it.unisalento.pas2425.parkingservice.repositories.ParkingRepository;
import it.unisalento.pas2425.parkingservice.service.ParkingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("ParkingService Unit Tests")
class ParkingServiceTest {

    @InjectMocks
    private ParkingService parkingService;

    @Mock
    private ParkingRepository parkingRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("blockParking - should reserve available parking")
    void blockParking_ReservesParking() {
        BlockParkingCommand cmd = new BlockParkingCommand();
        cmd.setParkingId("parking1");
        cmd.setBuyerId("buyer1");
        cmd.setSagaId("saga1");

        Parking parking = new Parking();
        parking.setId("parking1");
        parking.setProviderUserId("seller1");
        parking.setStatus(ParkingStatus.AVAILABLE);
        parking.setReservationAttemptList(new ArrayList<>());

        when(parkingRepository.findById("parking1")).thenReturn(Optional.of(parking));

        parkingService.blockParking(cmd);

        assertEquals(ParkingStatus.RESERVED, parking.getStatus());
        assertEquals(1, parking.getReservationAttemptList().size());

        verify(parkingRepository, times(1)).save(parking);
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq("saga-topic-exchange"),
                eq("events.parking.blockParking"),
                any(BlockParkingEvent.class)
        );
    }


    @Test
    @DisplayName("exchange - should mark parking as occupied")
    void exchange_Successful() {
        ExchangeParkingCommand cmd = new ExchangeParkingCommand();
        cmd.setParkingId("parking123");
        cmd.setBuyerId("buyer123");
        cmd.setSagaId("saga123");

        Parking parking = new Parking();
        parking.setId("parking123");
        parking.setStatus(ParkingStatus.RESERVED);
        parking.setStartTime(Date.from(Instant.now().minusSeconds(60)));

        when(parkingRepository.findById("parking123")).thenReturn(Optional.of(parking));

        parkingService.exchange(cmd);

        assertEquals(ParkingStatus.OCCUPIED, parking.getStatus());
        assertEquals("buyer123", parking.getProviderUserId());
        verify(parkingRepository).save(parking);
        verify(rabbitTemplate).convertAndSend(
                eq("saga-topic-exchange"),
                eq("events.parking.exchangeParking"),
                any(ExchangeParkingEvent.class)
        );    }

    @Test
    @DisplayName("rollbackReset - should restore parking state")
    void rollbackReset_ShouldResetParking() {
        ResetCommandParking cmd = new ResetCommandParking();
        cmd.setSagaId("sagaX");
        cmd.setSellerId("seller1");
        Date originalStart = new Date();
        cmd.setOriginalStartTime(originalStart);

        ReservationAttempt attempt = new ReservationAttempt();
        attempt.setSagaId("sagaX");

        Parking parking = new Parking();
        parking.setId("parkingX");
        parking.setStatus(ParkingStatus.RESERVED);
        parking.setReservationAttemptList(new ArrayList<>(List.of(attempt)));

        when(parkingRepository.findById("seller1")).thenReturn(Optional.of(parking));

        parkingService.rollbackReset(cmd);

        assertTrue(parking.getReservationAttemptList().isEmpty());
        assertEquals(ParkingStatus.AVAILABLE, parking.getStatus());
        assertEquals(originalStart, parking.getStartTime());
        verify(parkingRepository).save(parking);
    }

    @Test
    @DisplayName("cleanReservations - should clear attempts")
    void cleanReservations_ShouldClearList() {
        Parking parking = new Parking();
        parking.setId("p1");
        parking.setReservationAttemptList(new ArrayList<>(List.of(new ReservationAttempt())));

        SagaCompletedCommand cmd = new SagaCompletedCommand();
        cmd.setParkingId("p1");

        when(parkingRepository.findById("p1")).thenReturn(Optional.of(parking));

        parkingService.cleanReservations(cmd);

        assertTrue(parking.getReservationAttemptList().isEmpty());
        verify(parkingRepository).save(parking);
    }

    @Test
    @DisplayName("blockParking - should fail if parking not found")
    void blockParking_ParkingNotFound() {
        BlockParkingCommand cmd = new BlockParkingCommand();
        cmd.setParkingId("notFound");
        cmd.setBuyerId("buyer1");
        cmd.setSagaId("saga1");
        when(parkingRepository.findById("notFound")).thenReturn(Optional.empty());

        parkingService.blockParking(cmd);

        verify(rabbitTemplate).convertAndSend(
                eq("saga-topic-exchange"),
                eq("events.parking.blockParking"),
                any(BlockParkingEvent.class)
        );    }
}
