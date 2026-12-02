package it.unisalento.pas2425.walletservice.service;

import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.AllocateTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.ExchangeTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.ExchangeTokenEvent;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.TokenAllocationEvent;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.ResetCommandWallet;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.TokenAllocationRollBackCommand;
import it.unisalento.pas2425.walletservice.domain.TokenBlock;
import it.unisalento.pas2425.walletservice.domain.Transaction;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.repositories.TransactionRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("WalletSagaService Unit Tests")
class WalletSagaServiceTest {

    @InjectMocks
    private WalletSagaService walletSagaService;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("allocateToken - should allocate tokens successfully")
    void allocateToken_Success() {
        AllocateTokenCommand command = new AllocateTokenCommand();
        command.setBuyerId("buyer123");
        command.setAmount(50);
        command.setSagaId("saga1");

        Wallet wallet = new Wallet();
        wallet.setIdUser("buyer123");
        wallet.setToken(100);
        wallet.setBlockedTokens(new ArrayList<>());

        when(walletRepository.findByIdUser("buyer123")).thenReturn(Optional.of(wallet));

        walletSagaService.allocateToken(command);

        assertEquals(50, wallet.getToken());
        assertEquals(1, wallet.getBlockedTokens().size());
        verify(walletRepository).save(wallet);
        verify(rabbitTemplate).convertAndSend(eq("saga-topic-exchange"), eq("events.wallet.allocated_token"), any(TokenAllocationEvent.class));
    }

    @Test
    @DisplayName("allocateToken - should send failure event on insufficient funds")
    void allocateToken_Failure_InsufficientFunds() {
        AllocateTokenCommand command = new AllocateTokenCommand();
        command.setBuyerId("buyer123");
        command.setAmount(50);
        command.setSagaId("saga1");

        Wallet wallet = new Wallet();
        wallet.setIdUser("buyer123");
        wallet.setToken(30);
        wallet.setBlockedTokens(new ArrayList<>());

        when(walletRepository.findByIdUser("buyer123")).thenReturn(Optional.of(wallet));

        walletSagaService.allocateToken(command);

        verify(rabbitTemplate).convertAndSend(eq("saga-topic-exchange"), eq("events.wallet.failed_token_allocation"), any(TokenAllocationEvent.class));
    }

    @Test
    @DisplayName("rollBackTokenAllocation - should refund and remove block")
    void rollBackTokenAllocation_Success() {
        TokenAllocationRollBackCommand command = new TokenAllocationRollBackCommand();
        command.setBuyerId("buyer123");
        command.setAmount(50);
        command.setSagaId("saga1");

        TokenBlock block = new TokenBlock();
        block.setSagaId("saga1");
        block.setAmount(50);

        Wallet wallet = new Wallet();
        wallet.setIdUser("buyer123");
        wallet.setToken(0);
        wallet.setBlockedTokens(new ArrayList<>(List.of(block)));

        when(walletRepository.findByIdUser("buyer123")).thenReturn(Optional.of(wallet));

        walletSagaService.rollBackTokenAllocation(command);

        assertEquals(50, wallet.getToken());
        assertTrue(wallet.getBlockedTokens().isEmpty());
        verify(walletRepository).save(wallet);
    }

    @Test
    @DisplayName("rollBackReset - should refund blocked token")
    void rollBackReset_Success() {
        ResetCommandWallet command = new ResetCommandWallet();
        command.setBuyerId("buyer1");
        command.setSagaId("saga42");

        TokenBlock block = new TokenBlock();
        block.setSagaId("saga42");
        block.setAmount(20);

        Wallet wallet = new Wallet();
        wallet.setIdUser("buyer1");
        wallet.setToken(0);
        wallet.setBlockedTokens(new ArrayList<>(List.of(block)));

        when(walletRepository.findByIdUser("buyer1")).thenReturn(Optional.of(wallet));

        walletSagaService.rollBackReset(command);

        assertEquals(20, wallet.getToken());
        assertTrue(wallet.getBlockedTokens().isEmpty());
        verify(walletRepository).save(wallet);
    }

    @Test
    @DisplayName("exchangeToken - should complete exchange and record transaction")
    void exchangeToken_Success() {
        ExchangeTokenCommand command = new ExchangeTokenCommand();
        command.setSagaId("saga99");
        command.setBuyerId("buyer99");
        command.setSellerId("seller99");
        command.setAmount(60);
        command.setParkingId("parkingABC");

        TokenBlock block = new TokenBlock();
        block.setSagaId("saga99");
        block.setAmount(60);

        Wallet buyer = new Wallet();
        buyer.setIdUser("buyer99");
        buyer.setBlockedTokens(new ArrayList<>(List.of(block)));

        Wallet seller = new Wallet();
        seller.setIdUser("seller99");
        seller.setToken(100);

        when(walletRepository.findByIdUser("buyer99")).thenReturn(Optional.of(buyer));
        when(walletRepository.findByIdUser("seller99")).thenReturn(Optional.of(seller));

        walletSagaService.exchangeToken(command);

        assertEquals(160, seller.getToken());
        assertTrue(buyer.getBlockedTokens().isEmpty());
        verify(walletRepository).save(buyer);
        verify(walletRepository).save(seller);
        verify(transactionRepository).save(any(Transaction.class));
        verify(rabbitTemplate).convertAndSend(eq("saga-topic-exchange"), eq("events.wallet.tokenExchange"), any(ExchangeTokenEvent.class));
    }
}
