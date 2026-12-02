package it.unisalento.pas2425.walletservice.repositories;

import it.unisalento.pas2425.walletservice.domain.Wallet;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface WalletRepository extends MongoRepository<Wallet, String> {

    Optional<Wallet> findByIdWallet(String id);

    Optional<Wallet> findByIdUser(String id);


}
