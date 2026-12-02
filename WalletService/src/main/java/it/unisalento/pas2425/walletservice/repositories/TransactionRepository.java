package it.unisalento.pas2425.walletservice.repositories;

import it.unisalento.pas2425.walletservice.domain.Transaction;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;


public interface TransactionRepository extends MongoRepository<Transaction, String> {

    Optional<Transaction> findByTransactionId(String id);

    List<Transaction> findByBuyerId(String id);

}
