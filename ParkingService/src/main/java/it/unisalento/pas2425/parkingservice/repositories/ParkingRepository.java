package it.unisalento.pas2425.parkingservice.repositories;

import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.Parking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingRepository extends MongoRepository<Parking, String> {

    Optional<Parking> findById(String id);

    Optional<Parking> findByLatitudeAndLongitude(double latitude, double longitude);

    List<Parking> findByProviderUserId(String providerUserId);

}
