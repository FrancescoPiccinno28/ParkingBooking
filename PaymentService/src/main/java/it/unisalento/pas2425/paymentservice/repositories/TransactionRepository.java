package it.unisalento.pas2425.paymentservice.repositories;

import it.unisalento.pas2425.paymentservice.domain.PaymentPurpose;
import it.unisalento.pas2425.paymentservice.domain.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;


public interface TransactionRepository extends MongoRepository<Transaction, String> {

    Optional<Transaction> findById(String id);

    List<Transaction> findByUserId(String id);

    Optional<Transaction> findByUserIdAndId(String userId, String id);

    List<Transaction> findByUserIdAndPurpose (String userId, PaymentPurpose paymentPurpose);

    List<Transaction> findByUserIdAndPurposeNot(String userId, PaymentPurpose paymentPurposeExcluded);
}

