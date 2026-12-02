package it.unisalento.pas2425.bookingservice.repositories;

import it.unisalento.pas2425.bookingservice.domain.SagaState;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SagaStateRepository extends MongoRepository<SagaState, String> {

    Optional<SagaState> findById(String id);

    List<SagaState> findByParkingId(String buyerId);


    //tutti i sagaState relativi ad un parcheggio tranne uno specificato
    List<SagaState> findByParkingIdAndIdNot(String parkingId, String excludedSagaId);
    //univoca
    Optional<SagaState> findByBuyerIdAndParkingId(String buyerId, String parkingId);


    @Aggregation(pipeline = {
            "{ '$match': { 'buyerId': ?0, 'sagaStatus': { '$nin': ['FAILED','COMPLETED'] } } }"
    })
    List<SagaState> findAllByBuyerIdExcludingFailedAndCompleted(String buyerId);

    @Aggregation(pipeline = {
            "{ '$match': { 'parkingId': ?0, 'sagaStatus': { '$nin': ['FAILED','COMPLETED'] } } }"
    })
    List<SagaState> findAllByParkingIdExcludingFailedAndCompleted(String parkingId);
}
