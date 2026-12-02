package it.unisalento.pas2425.walletservice.restcontrollers;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.repositories.AdminWalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import it.unisalento.pas2425.walletservice.security.JwtUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WalletRestController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("WalletRestController Integration Tests")
public class WalletRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private WalletRepository walletRepository;

    @MockitoBean
    private AdminWalletRepository adminWalletRepository;

    @MockitoBean
    private JwtUtilities jwtUtilities;

    private final String VALID_JWT = "Bearer test.jwt.token";
    private final String USER_ID = "user123";

    private void mockJwtExtraction() {
        when(jwtUtilities.extractClaim(anyString(), any())).thenReturn(USER_ID);
    }

    @Test
    @DisplayName("GET /api/wallet/get - should return wallet info")
    void getWallet_Success() throws Exception {
        mockJwtExtraction();

        Wallet wallet = new Wallet();
        wallet.setIdWallet("wallet123");
        wallet.setIdUser(USER_ID);
        wallet.setToken(100);
        wallet.setBlockedTokens(Collections.emptyList());

        when(walletRepository.findByIdUser(USER_ID)).thenReturn(Optional.of(wallet));

        mockMvc.perform(get("/api/wallet/get")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idWallet").value("wallet123"))
                .andExpect(jsonPath("$.idUser").value(USER_ID))
                .andExpect(jsonPath("$.token").value(100));
    }

    @Test
    @DisplayName("POST /api/wallet/add - should create wallet")
    void addWallet_Success() throws Exception {
        mockJwtExtraction();

        when(walletRepository.findByIdUser(USER_ID)).thenReturn(Optional.empty());

        Wallet savedWallet = new Wallet();
        savedWallet.setIdWallet("newWalletId");
        savedWallet.setIdUser(USER_ID);
        savedWallet.setToken(0);
        savedWallet.setBlockedTokens(Collections.emptyList());

        doAnswer(invocation -> {
            Wallet w = invocation.getArgument(0);
            w.setIdWallet("newWalletId"); // Simula il comportamento di MongoDB che setta l'id
            return w;
        }).when(walletRepository).save(any(Wallet.class));

        mockMvc.perform(post("/api/wallet/add")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idWallet").value("newWalletId"))
                .andExpect(jsonPath("$.idUser").value(USER_ID))
                .andExpect(jsonPath("$.token").value(0));
    }

    @Test
    @DisplayName("POST /api/wallet/addFunds - should increase token balance")
    void addFunds_Success() throws Exception {
        mockJwtExtraction();

        Wallet wallet = new Wallet();
        wallet.setIdUser(USER_ID);
        wallet.setToken(50);

        when(walletRepository.findByIdUser(USER_ID)).thenReturn(Optional.of(wallet));

        mockMvc.perform(post("/api/wallet/addFunds")
                        .param("amount", "25")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(content().string("Fondi aggiunti con successo: 25.0"));

        verify(walletRepository).save(wallet);
        assert wallet.getToken() == 75;
    }

    @Test
    @DisplayName("POST /api/wallet/removeFunds - should decrease token balance")
    void removeFunds_Success() throws Exception {
        mockJwtExtraction();

        Wallet wallet = new Wallet();
        wallet.setIdUser(USER_ID);
        wallet.setToken(100);

        when(walletRepository.findByIdUser(USER_ID)).thenReturn(Optional.of(wallet));

        mockMvc.perform(post("/api/wallet/removeFunds")
                        .param("amount", "30")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(content().string("Fondi rimossi con successo: 30.0"));

        verify(walletRepository).save(wallet);
        assert wallet.getToken() == 70;
    }

    @Test
    @DisplayName("GET /api/wallet/get - should return Unauthorized if JWT is invalid")
    void getWallet_InvalidJwt() throws Exception {
        when(jwtUtilities.extractClaim(anyString(), any())).thenThrow(new RuntimeException("invalid jwt"));

        mockMvc.perform(get("/api/wallet/get")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Token non valido"));
    }

    @Test
    @DisplayName("POST /api/wallet/add - should return Conflict if wallet exists")
    void addWallet_AlreadyExists() throws Exception {
        mockJwtExtraction();

        Wallet existingWallet = new Wallet();
        existingWallet.setIdUser(USER_ID);

        when(walletRepository.findByIdUser(USER_ID)).thenReturn(Optional.of(existingWallet));

        mockMvc.perform(post("/api/wallet/add")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isConflict())
                .andExpect(content().string("all'utente è già associato un portafoglio"));
    }

    @Test
    @DisplayName("POST /api/wallet/clear-blocked-tokens - should clear all tokens")
    void clearBlockedTokens_Success() throws Exception {
        Wallet wallet = new Wallet();
        wallet.setBlockedTokens(Collections.singletonList(new it.unisalento.pas2425.walletservice.domain.TokenBlock()));

        when(walletRepository.findAll()).thenReturn(Collections.singletonList(wallet));

        mockMvc.perform(post("/api/wallet/clear-blocked-tokens")
                        .header("Authorization", VALID_JWT))
                .andExpect(status().isOk());

        verify(walletRepository).save(wallet);
        assert wallet.getBlockedTokens().isEmpty();
    }
}
