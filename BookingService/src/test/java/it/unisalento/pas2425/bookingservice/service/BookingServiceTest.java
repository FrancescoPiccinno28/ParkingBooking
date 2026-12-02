package it.unisalento.pas2425.bookingservice.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import it.unisalento.pas2425.bookingservice.contracts.commands.parking.BlockParkingCommand;
import it.unisalento.pas2425.bookingservice.contracts.commands.parking.SagaCompletedCommand;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ParkingDeleteNotification;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.ExchangeTokenEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.TokenAllocationEvent;
import it.unisalento.pas2425.bookingservice.domain.Reservation;
import it.unisalento.pas2425.bookingservice.domain.SagaState;
import it.unisalento.pas2425.bookingservice.domain.SagaStatus;
import it.unisalento.pas2425.bookingservice.repositories.ReservationRepository;
import it.unisalento.pas2425.bookingservice.repositories.SagaStateRepository;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private SagaStateRepository sagaStateRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private BookingService service;

    private SagaState saga;

    @BeforeEach
    void setUp() {

        saga = new SagaState();
        saga.setId("saga-1");
        saga.setBuyerId("buyer-1");
        saga.setSellerId("seller-1");
        saga.setParkingId("park-1");
        saga.setAmount(5);
        saga.setStatus(SagaStatus.PENDING_PARKING_BLOCK);
        saga.setCreatedAt(new Date());

        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), any(Object.class));    }

    @Test
    void startParkingBlocking_shouldUpdateStateAndSave() {
        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));

        service.startParkingBlocking("saga-1");

        assertEquals(SagaStatus.PENDING_PARKING_BLOCK, saga.getStatus());
        verify(sagaStateRepository).save(saga);
    }

    @Test
    void rollBackTokenAllocation_shouldMarkFailedAndSave() {
        TokenAllocationEvent evt = new TokenAllocationEvent();
        evt.setSagaId("saga-1");
        evt.setMessage("error msg");
        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));

        service.rollBackTokenAllocation(evt);

        assertEquals(SagaStatus.FAILED, saga.getStatus());
        assertTrue(saga.getMessage().contains("Parking blocking operation failed"));
        verify(sagaStateRepository).save(saga);
    }

    @Test
    void rollBackExchangeToken_shouldMarkFailedAndSave() {
        ExchangeTokenEvent evt = new ExchangeTokenEvent();
        evt.setSagaId("saga-1");
        evt.setMessage("exchange error");
        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));

        service.rollBackExchangeToken(evt);

        assertEquals(SagaStatus.FAILED, saga.getStatus());
        assertTrue(saga.getMessage().contains("Exchange token operation failed"));
        verify(sagaStateRepository).save(saga);
    }

    @Test
    void manageTokenAllocationEvent_onFailure_shouldMarkFailedOnly() {
        TokenAllocationEvent evt = new TokenAllocationEvent();
        evt.setSagaId("saga-1");
        evt.setStatusCode(1);
        evt.setMessage("alloc fail");
        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));

        service.manageTokenAllocationEvent(evt);

        assertEquals(SagaStatus.FAILED, saga.getStatus());
        assertTrue(saga.getMessage().contains("Token allocation failed"));
        verify(sagaStateRepository).save(saga);
    }

    @Test
    void manageTokenAllocationEvent_onSuccess_shouldInvokeStartParkingBlocking() {
        TokenAllocationEvent evt = new TokenAllocationEvent();
        evt.setSagaId("saga-1");
        evt.setStatusCode(0);

        // Quando findById viene chiamato, restituisci l'Optional dell' oggetto saga
        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));


        service.manageTokenAllocationEvent(evt);


        ArgumentCaptor<SagaState> sagaStateCaptor = ArgumentCaptor.forClass(SagaState.class);
        verify(sagaStateRepository, times(1)).save(sagaStateCaptor.capture()); // Verify save is called
        SagaState capturedSaga = sagaStateCaptor.getValue();
        assertEquals(SagaStatus.PENDING_PARKING_BLOCK, capturedSaga.getStatus());
        assertNotNull(capturedSaga.getUpdatedAt());

        verify(rabbitTemplate).convertAndSend(eq("saga-topic-exchange"), eq("commands-parking.blockParking"), any(BlockParkingCommand.class));
    }


    @Test
    void manageExchangeTokenEvent_onSuccess_shouldSaveReservationAndCompleteSaga() {
        ExchangeTokenEvent evt = new ExchangeTokenEvent();
        evt.setSagaId("saga-1");
        evt.setStatusCode(0);
        evt.setMessage("ok");
        evt.setTransactionId("tx-123");
        evt.setTokenUsed(3.0);

        saga.setLatitude(10.0);
        saga.setLongitude(20.0);

        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));
        when(sagaStateRepository.findByParkingIdAndIdNot("park-1", "saga-1"))
                .thenReturn(Collections.emptyList());

        service.manageExchangeTokenEvent(evt);

        assertEquals(SagaStatus.COMPLETED, saga.getStatus());
        assertTrue(saga.getMessage().contains("ok"));
        verify(reservationRepository).save(any(Reservation.class));
    }

    @Test
    void manageParkingDeletion_shouldFailEachSagaInList() {
        ParkingDeleteNotification notif = new ParkingDeleteNotification();
        notif.setSagaIds(List.of("saga-1", "saga-2"));

        SagaState other = new SagaState();
        other.setId("saga-2");

        when(sagaStateRepository.findById("saga-1"))
                .thenReturn(Optional.of(saga));
        when(sagaStateRepository.findById("saga-2"))
                .thenReturn(Optional.of(other));

        service.manageParkingDeletion(notif);

        assertEquals(SagaStatus.FAILED, saga.getStatus());
        assertEquals(SagaStatus.FAILED, other.getStatus());
        verify(sagaStateRepository, times(2)).save(any(SagaState.class));
    }
}