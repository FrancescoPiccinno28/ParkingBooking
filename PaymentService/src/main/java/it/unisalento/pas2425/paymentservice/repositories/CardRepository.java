package it.unisalento.pas2425.paymentservice.repositories;

import it.unisalento.pas2425.paymentservice.domain.Card;
import it.unisalento.pas2425.paymentservice.domain.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;


public interface CardRepository extends MongoRepository<Card, String> {

    Optional<Card> findById(String id);

    Optional<Card> findByCardIdentifier(String cardIdentifier);

    List<Card> findByUserId(String id);

    //trova tutte le carte tranne una (serve per settare la preferred)
    List<Card> findByUserIdAndIdNot(String userId, String id);

    Optional<Card> findByUserIdAndIsPreferredTrue(String userId);


}
