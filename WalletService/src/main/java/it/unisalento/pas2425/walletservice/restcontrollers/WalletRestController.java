package it.unisalento.pas2425.walletservice.restcontrollers;

import it.unisalento.pas2425.walletservice.domain.TokenBlock;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.dto.WalletDTO;
import it.unisalento.pas2425.walletservice.repositories.AdminWalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import it.unisalento.pas2425.walletservice.security.JwtUtilities;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;


import java.util.*;

@RestController
@RequestMapping("/api/wallet")
public class WalletRestController {

    @Autowired
    private JwtUtilities jwtUtilities;
    @Autowired
    private AdminWalletRepository adminWalletRepository;


    @Autowired
    private WalletRepository walletRepository;

//    @Autowired
//    private RabbitTemplate rabbitTemplate;


    @RequestMapping(value = "/get",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getWallet( @RequestHeader("Authorization") String jwtToken) {

        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;

        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token non valido");
        }

        //se per qualche motivo l'user passato dal jwt non ha un wallet
        if(walletRepository.findByIdUser(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("L'utente non ha associato un portafoglio");
        }
        System.out.println(userIdFromToken);


        Optional<?> wallet = walletRepository.findByIdUser(userIdFromToken);
        if (wallet.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        WalletDTO walletDTO = new WalletDTO();
        Wallet walletEntity = (Wallet) wallet.get();
        walletDTO.setIdWallet(walletEntity.getIdWallet());
        walletDTO.setIdUser(walletEntity.getIdUser());
        walletDTO.setToken(walletEntity.getToken());
        walletDTO.setBlockedTokens(walletEntity.getBlockedTokens());

        System.out.println(adminWalletRepository.findById("singletonAdminWalletDocument"));
        return ResponseEntity.ok(walletDTO);
    }

    @RequestMapping(value = "/add",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> addWallet(@RequestHeader("Authorization") String jwtToken) {
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;

        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token non valido");
        }


        String userEmailFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("sub", String.class));


        Optional<?> existingWallet = walletRepository.findByIdUser(userIdFromToken);
        if(!existingWallet.isEmpty()){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("all'utente è già associato un portafoglio");
        }

        Wallet wallet = new Wallet();
        WalletDTO walletDTO = new WalletDTO();
        Date now = new Date();

        wallet.setCreatedAt(now);
        wallet.setUpdatedAt(now);
        wallet.setIdUser(userIdFromToken);
        wallet.setToken(0);
        wallet.setBlockedTokens(new ArrayList<>());

        walletRepository.save(wallet);
        walletDTO.setIdWallet(wallet.getIdWallet());
        walletDTO.setIdUser(wallet.getIdUser());

        List<TokenBlock> blocked = wallet.getBlockedTokens();
        walletDTO.setBlockedTokens(blocked);




        walletDTO.setBlockedTokens(wallet.getBlockedTokens());


        return ResponseEntity.ok(walletDTO);
    }









    //restController da eliminare, mi serviva solo per poter aggiungere fondi e testare il saga
    @RequestMapping(value = "/addFunds",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> addFunds(@RequestParam("amount") double amount, @RequestHeader("Authorization") String jwtToken) {


        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token non valido");
        }

        //se per qualche motivo l'user passato dal jwt non ha un wallet
        if(walletRepository.findByIdUser(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("L'utente non ha associato un portafoglio");
        }

        Wallet wallet = walletRepository.findByIdUser(userIdFromToken).get();
        wallet.setToken(wallet.getToken() + amount);
        walletRepository.save(wallet);

        return ResponseEntity.ok("Fondi aggiunti con successo: "+ amount);
    }
    //restController da eliminare, mi serviva solo per poter rimuovere fondi e testare il saga
    @RequestMapping(value = "/removeFunds",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> removeFunds(@RequestParam("amount") double amount, @RequestHeader("Authorization") String jwtToken) {


        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token non valido");
        }

        //se per qualche motivo l'user passato dal jwt non ha un wallet
        if(walletRepository.findByIdUser(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("L'utente non ha associato un portafoglio");
        }

        Wallet wallet = walletRepository.findByIdUser(userIdFromToken).get();
        wallet.setToken(wallet.getToken() - amount);
        walletRepository.save(wallet);

        return ResponseEntity.ok("Fondi rimossi con successo: "+ amount);
    }






    
}