package it.unisalento.pas2425.walletservice.service;

import it.unisalento.pas2425.walletservice.configuration.RabbitPaymentConfig;
import it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentEventDTO;
import it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentMessageDTO;
import it.unisalento.pas2425.walletservice.domain.AdminWallet;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.domain.paymentdomain.PaymentPurpose;
import it.unisalento.pas2425.walletservice.repositories.AdminWalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.mockito.Mock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletPaymentServiceTest {

    private WalletPaymentService walletPaymentService;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private RabbitTemplate rabbitTemplate;
    @Mock
    private AdminWalletRepository adminWalletRepository;

    @BeforeEach
    void setUp() {
        walletRepository = mock(WalletRepository.class);
        rabbitTemplate = mock(RabbitTemplate.class);
        adminWalletRepository = mock(AdminWalletRepository.class);

        walletPaymentService = new WalletPaymentService();
        setField(walletPaymentService, "walletRepository", walletRepository);
        setField(walletPaymentService, "rabbitTemplate", rabbitTemplate);
        setField(walletPaymentService, "adminWalletRepository", adminWalletRepository);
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
    @DisplayName("manageFund - payment - should distribute tokens to user and admin")
    void manageFund_Payment_Success() {
        PaymentMessageDTO cmd = new PaymentMessageDTO();
        cmd.setUserId("user123");
        cmd.setAmount(100);
        cmd.setAdminPercentage(0.2);
        cmd.setPaymentPurpose(PaymentPurpose.PAYMENT);
        cmd.setTransactionId("tx123");

        Wallet userWallet = new Wallet();
        userWallet.setIdUser("user123");
        userWallet.setToken(0);

        Wallet adminWallet = new Wallet();
        adminWallet.setIdUser("adminUser");
        adminWallet.setToken(50);

        AdminWallet adminWalletDoc = new AdminWallet();
        adminWalletDoc.setAdminWalletId("adminWalletId");

        when(walletRepository.findByIdUser("user123")).thenReturn(Optional.of(userWallet));
        when(adminWalletRepository.findById("singletonAdminWalletDocument")).thenReturn(Optional.of(adminWalletDoc));
        when(walletRepository.findById("adminWalletId")).thenReturn(Optional.of(adminWallet));

        walletPaymentService.manageFund(cmd);

        assertEquals(80, userWallet.getToken());
        assertEquals(70, adminWallet.getToken());

        verify(walletRepository).save(userWallet);
        verify(walletRepository).save(adminWallet);

        ArgumentCaptor<PaymentEventDTO> captor = ArgumentCaptor.forClass(PaymentEventDTO.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitPaymentConfig.PAYMENT_EVENT_QUEUE_NAME), captor.capture());
        PaymentEventDTO event = captor.getValue();

        assertEquals(0, event.getStatusCode());
        assertEquals("Funds managed successfully", event.getMessage());
        assertEquals("tx123", event.getTransactionId());
        assertEquals(20.0, event.getAdminAmount());
        assertEquals("adminUser", event.getAdminId());
    }

    @Test
    @DisplayName("manageFund - withdraw - should subtract tokens from user wallet")
    void manageFund_Withdraw_Success() {
        PaymentMessageDTO cmd = new PaymentMessageDTO();
        cmd.setUserId("user123");
        cmd.setAmount(30);
        cmd.setPaymentPurpose(PaymentPurpose.WITHDRAW);
        cmd.setTransactionId("tx456");

        Wallet wallet = new Wallet();
        wallet.setIdUser("user123");
        wallet.setToken(100);

        when(walletRepository.findByIdUser("user123")).thenReturn(Optional.of(wallet));

        walletPaymentService.manageFund(cmd);

        assertEquals(70, wallet.getToken());
        verify(walletRepository).save(wallet);

        ArgumentCaptor<PaymentEventDTO> captor = ArgumentCaptor.forClass(PaymentEventDTO.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitPaymentConfig.PAYMENT_EVENT_QUEUE_NAME), captor.capture());
        PaymentEventDTO event = captor.getValue();

        assertEquals(0, event.getStatusCode());
        assertEquals("Funds managed successfully", event.getMessage());
        assertEquals("tx456", event.getTransactionId());
    }

    @Test
    @DisplayName("manageFund - wallet not found - should return failure event")
    void manageFund_WalletNotFound() {
        PaymentMessageDTO cmd = new PaymentMessageDTO();
        cmd.setUserId("nonexistentUser");
        cmd.setAmount(100);
        cmd.setPaymentPurpose(PaymentPurpose.PAYMENT);
        cmd.setTransactionId("tx789");

        when(walletRepository.findByIdUser("nonexistentUser")).thenReturn(Optional.empty());

        walletPaymentService.manageFund(cmd);

        ArgumentCaptor<PaymentEventDTO> captor = ArgumentCaptor.forClass(PaymentEventDTO.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitPaymentConfig.PAYMENT_EVENT_QUEUE_NAME), captor.capture());
        PaymentEventDTO event = captor.getValue();

        assertEquals(1, event.getStatusCode());
        assertEquals("Invalid operation: wallet not found", event.getMessage());
        assertEquals("tx789", event.getTransactionId());
    }
}
