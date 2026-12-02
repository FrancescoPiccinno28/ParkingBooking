package it.unisalento.pas2425.paymentservice.service;

import it.unisalento.pas2425.paymentservice.contracts.PaymentEventDTO;
import it.unisalento.pas2425.paymentservice.domain.PaymentPurpose;
import it.unisalento.pas2425.paymentservice.domain.Transaction;
import it.unisalento.pas2425.paymentservice.domain.TransactionStatus;
import it.unisalento.pas2425.paymentservice.repositories.PaymentConfigurationRepository;
import it.unisalento.pas2425.paymentservice.repositories.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private TransactionRepository transactionRepository;
    private PaymentConfigurationRepository paymentConfigurationRepository;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        paymentConfigurationRepository = mock(PaymentConfigurationRepository.class);

        paymentService = new PaymentService(transactionRepository);
        setField(paymentService, "paymentConfigurationRepository", paymentConfigurationRepository);
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("managePaymentEvent - success case")
    void managePaymentEvent_Success() {
        Transaction t = new Transaction();
        t.setId("txn1");
        t.setStatus(TransactionStatus.PENDING);

        PaymentEventDTO event = new PaymentEventDTO();
        event.setTransactionId("txn1");
        event.setStatusCode(0);
        event.setAdminAmount(10.0);
        event.setAdminId("admin123");

        when(transactionRepository.findById("txn1")).thenReturn(Optional.of(t));

        paymentService.managePaymentEvent(event);

        // Verifica che la transazione utente sia stata aggiornata
        assertEquals(TransactionStatus.COMPLETED, t.getStatus());

        // Verifica che siano state salvate 2 transazioni: una dell'utente e una per l'admin
        verify(transactionRepository, times(2)).save(any(Transaction.class));
        verify(transactionRepository).save(argThat(tx ->
                "admin123".equals(tx.getUserId()) &&
                        tx.getAmount() == 10.0 &&
                        tx.getPurpose() == PaymentPurpose.ADMIN_PROFIT &&
                        tx.getStatus() == TransactionStatus.COMPLETED
        ));
    }

    @Test
    @DisplayName("managePaymentEvent - failure case")
    void managePaymentEvent_Failure() {
        Transaction t = new Transaction();
        t.setId("txn1");
        t.setStatus(TransactionStatus.PENDING);

        PaymentEventDTO event = new PaymentEventDTO();
        event.setTransactionId("txn1");
        event.setStatusCode(1); // simula fallimento

        when(transactionRepository.findById("txn1")).thenReturn(Optional.of(t));

        paymentService.managePaymentEvent(event);

        assertEquals(TransactionStatus.FAILED, t.getStatus());
        verify(transactionRepository).save(t);
    }

    @Test
    @DisplayName("managePaymentEvent - transaction not found")
    void managePaymentEvent_TransactionNotFound() {
        PaymentEventDTO event = new PaymentEventDTO();
        event.setTransactionId("nonexistent");
        event.setStatusCode(0);

        when(transactionRepository.findById("nonexistent")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            paymentService.managePaymentEvent(event);
        });

        assertEquals("Transaction not found", ex.getMessage());
    }
}