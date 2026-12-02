package it.unisalento.pas2425.bookingservice.restcontrollers;

import it.unisalento.pas2425.bookingservice.domain.Reservation;
import it.unisalento.pas2425.bookingservice.dto.ReservationDTO;
import it.unisalento.pas2425.bookingservice.dto.ReservationListDTO;
import it.unisalento.pas2425.bookingservice.repositories.ReservationRepository;
import it.unisalento.pas2425.bookingservice.security.JwtUtilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationRestController {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private JwtUtilities jwtUtilities;

    @GetMapping("/getOwn")
    public ResponseEntity<?> findOwnReservations(@RequestHeader("Authorization") String jwtToken) {


        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token jwt non valido");
        }


        List<ReservationDTO> list = new ArrayList<ReservationDTO>();
        List<Reservation> reservations = reservationRepository.findByBuyerId(userIdFromToken);

        for(Reservation r: reservations){
            ReservationDTO reservationDTO = new ReservationDTO();
            reservationDTO.setId(r.getId());
            reservationDTO.setStartTime(r.getStartTime()); // non penso che la reservation abbia bisogno di endTime
            reservationDTO.setParkingId(r.getParkingId());
            reservationDTO.setSagaId(r.getSagaId());
            reservationDTO.setUserId(userIdFromToken);
            reservationDTO.setTokenUsed(r.getTokenUsed());
            reservationDTO.setCreatedAt(r.getCreatedAt());
            reservationDTO.setStartTime(r.getStartTime());
            reservationDTO.setLatitude(r.getLatitude());
            reservationDTO.setLongitude(r.getLongitude());

            list.add(reservationDTO);
        }


        ReservationListDTO listDTO = new ReservationListDTO();
        listDTO.setReservations(list);

        return ResponseEntity.ok(listDTO);
    }

    @GetMapping("/getOwnByParking/{id}")
    public ResponseEntity<?> findOwnReservationsByParkId(@RequestHeader("Authorization") String jwtToken, @PathVariable Long id) {


        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token jwt non valido");
        }


        List<ReservationDTO> list = new ArrayList<ReservationDTO>();
        List<Reservation> reservations = reservationRepository.findDistinctParkingIdByBuyerId(userIdFromToken);

        for(Reservation r: reservations){
            ReservationDTO reservationDTO = new ReservationDTO();
            reservationDTO.setId(r.getId());
            reservationDTO.setStartTime(r.getStartTime());
            reservationDTO.setParkingId(r.getParkingId());
            reservationDTO.setSagaId(r.getSagaId());
            reservationDTO.setUserId(userIdFromToken);
            reservationDTO.setTokenUsed(r.getTokenUsed());
            reservationDTO.setCreatedAt(r.getCreatedAt());

            list.add(reservationDTO);
        }


        ReservationListDTO listDTO = new ReservationListDTO();
        listDTO.setReservations(list);

        return ResponseEntity.ok(listDTO);
    }

}
