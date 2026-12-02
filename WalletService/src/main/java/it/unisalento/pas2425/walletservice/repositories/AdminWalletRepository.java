package it.unisalento.pas2425.walletservice.repositories;

import it.unisalento.pas2425.walletservice.domain.AdminWallet;
import it.unisalento.pas2425.walletservice.domain.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AdminWalletRepository extends MongoRepository<AdminWallet, String> {

        //per trovare l'oggetto serve usare findById("singletonAdminWalletDocument")
}
