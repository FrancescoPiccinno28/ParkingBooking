package it.unisalento.pas2425.bookingservice.repositories;

import it.unisalento.pas2425.bookingservice.domain.Reservation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends MongoRepository<Reservation, String> {

    Optional<Reservation> findById(String id);

    List<Reservation> findByBuyerId(String buyerId);

    List<Reservation> findByParkingId(String parkingId);

    List<Reservation> findDistinctParkingIdByBuyerId(String buyerId);


}
