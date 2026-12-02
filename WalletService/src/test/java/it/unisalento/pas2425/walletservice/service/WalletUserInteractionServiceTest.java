package it.unisalento.pas2425.walletservice.service;

import it.unisalento.pas2425.walletservice.domain.AdminWallet;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.repositories.AdminWalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletUserInteractionServiceTest {

    private WalletRepository walletRepository;
    private AdminWalletRepository adminWalletRepository;
    private WalletUserInteractionService walletUserInteractionService;

    @BeforeEach
    void setUp() {
        walletRepository = mock(WalletRepository.class);
        adminWalletRepository = mock(AdminWalletRepository.class);

        walletUserInteractionService = new WalletUserInteractionService();
        setField(walletUserInteractionService, "walletRepository", walletRepository);
        setField(walletUserInteractionService, "adminWalletRepository", adminWalletRepository);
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
    @DisplayName("updateWalletAdmin - should update admin wallet when found")
    void updateWalletAdmin_Success() {
        Wallet adminWallet = new Wallet();
        adminWallet.setIdWallet("wallet123");
        adminWallet.setIdUser("adminUser");

        when(walletRepository.findByIdUser("adminUser")).thenReturn(Optional.of(adminWallet));

        AdminWallet existingAdminDoc = new AdminWallet("oldWalletId");
        when(adminWalletRepository.findById("singletonAdminWalletDocument"))
                .thenReturn(Optional.of(existingAdminDoc));

        walletUserInteractionService.updateWalletAdmin("adminUser");

        verify(adminWalletRepository).save(argThat(saved -> saved.getAdminWalletId().equals("wallet123")));
    }

    @Test
    @DisplayName("createWalletForUser - should create wallet if not exists")
    void createWalletForUser_Success() {
        when(walletRepository.findByIdUser("newUser")).thenReturn(Optional.empty());

        walletUserInteractionService.createWalletForUser("newUser");

        verify(walletRepository).save(argThat(wallet ->
                wallet.getIdUser().equals("newUser") &&
                        wallet.getToken() == 0 &&
                        wallet.getBlockedTokens().isEmpty()
        ));
    }

    @Test
    @DisplayName("createWalletForUser - should not create if wallet already exists")
    void createWalletForUser_AlreadyExists() {
        Wallet existingWallet = new Wallet();
        existingWallet.setIdUser("existingUser");

        when(walletRepository.findByIdUser("existingUser")).thenReturn(Optional.of(existingWallet));

        assertDoesNotThrow(() -> walletUserInteractionService.createWalletForUser("existingUser"));
        verify(walletRepository, never()).save(any());
    }
}
