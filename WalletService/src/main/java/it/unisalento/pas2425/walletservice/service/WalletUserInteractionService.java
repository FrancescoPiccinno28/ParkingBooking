package it.unisalento.pas2425.walletservice.service;

import it.unisalento.pas2425.walletservice.domain.AdminWallet;
import it.unisalento.pas2425.walletservice.domain.TokenBlock;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.dto.WalletDTO;
import it.unisalento.pas2425.walletservice.repositories.AdminWalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class WalletUserInteractionService {

    @Autowired
    private AdminWalletRepository adminWalletRepository;
    @Autowired
    private WalletRepository walletRepository;

    public void updateWalletAdmin(String newAdminId){
        System.out.println("aggiorno admin wallet");
        Optional<Wallet> optionalAdminWallet = walletRepository.findByIdUser(newAdminId);
        if(optionalAdminWallet.isEmpty()){
            //se non c'è, potrebbe essere in fase di creazione, quindi aspetto qualche seondo e riprovo
            try{
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Sleep interrotto: " + e.getMessage());
            }
            optionalAdminWallet = walletRepository.findByIdUser(newAdminId);
            if (optionalAdminWallet.isEmpty()) {
                System.out.println("Unable to find new admin wallet");
                return;
            }
        }
        Wallet adminWalletFound = optionalAdminWallet.get();
        String newAdminWalletId = adminWalletFound.getIdWallet();


        //recupera l'unico wallet esistente legato all'id
        Optional<AdminWallet> existingAdminWalletDocument = adminWalletRepository.findById("singletonAdminWalletDocument");
        AdminWallet adminWalletToSave;
        if (existingAdminWalletDocument.isEmpty()) {
            // Se il documentoo non esiste, significa che è la prima volta che lo salviamo.
            adminWalletToSave = new AdminWallet(newAdminWalletId);
            System.out.println("WalletAdminUpdateService: Creating new AdminWallet document with ID: " + adminWalletToSave.getAdminWalletId());
        } else {
            // Se il documento con l'ID fisso esiste, lo recuperiamo e aggiorniamo il suo campo adminWalletId.
            adminWalletToSave = existingAdminWalletDocument.get();
            adminWalletToSave.setAdminWalletId(newAdminWalletId);
            System.out.println("WalletAdminUpdateService: Updating existing AdminWallet document with ID: " + adminWalletToSave.getAdminWalletId());
        }


        adminWalletRepository.save(adminWalletToSave);


    }

    public void createWalletForUser(String userId) {

        try{
            Optional<?> existingWallet = walletRepository.findByIdUser(userId);
            if(!existingWallet.isEmpty()){
                throw new NoSuchElementException();
            }

            Wallet wallet = new Wallet();
            Date now = new Date();

            wallet.setCreatedAt(now);
            wallet.setUpdatedAt(now);
            wallet.setIdUser(userId);
            wallet.setToken(0);
            wallet.setBlockedTokens(new ArrayList<>());

            System.out.println("Sto allocando il wallet");
            System.out.println(wallet.getIdUser());
            walletRepository.save(wallet);

            System.out.println("Wallet created");
            System.out.println("wallet user: " + wallet.getIdUser());
            System.out.println("wallet token: " + wallet.getToken());
            System.out.println("walletID:"+wallet.getIdWallet());

        }catch(Exception e){
            System.out.println("Unable to create wallet for user: " + userId);
            System.out.println(e.getMessage());
        }

    }
}
