package it.unisalento.pas2425.parkingservice.restcontrollers;

import it.unisalento.pas2425.parkingservice.contracts.events.ParkingDeleteNotification;
import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.ParkingStatus;
import it.unisalento.pas2425.parkingservice.domain.ReservationAttempt;
import it.unisalento.pas2425.parkingservice.dto.ParkingDTO;
import it.unisalento.pas2425.parkingservice.dto.ParkingListDTO;
import it.unisalento.pas2425.parkingservice.dto.ParkingQueryDTO;
import it.unisalento.pas2425.parkingservice.exceptions.ParkingExistsException;
import it.unisalento.pas2425.parkingservice.repositories.ParkingRepository;
import it.unisalento.pas2425.parkingservice.security.JwtUtilities;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/parking")
public class ParkingRestController {

    @Autowired
    private JwtUtilities jwtUtilities;

    @Autowired
    private ParkingRepository parkingRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;


    @RequestMapping(value="/",
            method=RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ParkingListDTO getAll() {
        List<ParkingDTO> list = new ArrayList<ParkingDTO>();
        List<Parking> parkings = parkingRepository.findAll();

        for (Parking parking : parkings) {
            ParkingDTO parkingDTO = new ParkingDTO();
            parkingDTO.setId(parking.getId());
            parkingDTO.setProviderUserId(parking.getProviderUserId());
            parkingDTO.setLatitude(parking.getLatitude());
            parkingDTO.setLongitude(parking.getLongitude());
            parkingDTO.setStartTime(parking.getStartTime());
            parkingDTO.setVehicleType(parking.getVehicleType());
            parkingDTO.setTokenRequested(parking.getTokenRequested());
            parkingDTO.setDetails(parking.getDetails());
            parkingDTO.setStatus(parking.getStatus());
            parkingDTO.setReservationAttemptList(parking.getReservationAttemptList());
            parkingDTO.setIndirizzo(parking.getIndirizzo());
            parkingDTO.setExpirationTime(parking.getExpirationTime());

            list.add(parkingDTO);
        }
        ParkingListDTO listDTO = new ParkingListDTO();
        listDTO.setParkingsList(list);

        return listDTO;
    }


    @PostMapping(
            value = "/batch",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ParkingListDTO getByIds(@RequestBody ParkingQueryDTO query) {

        List<String> ids = query.getRequestedParkingsIds();
        if ( ids == null ) {
            return null;
        }

        // Recupera tutti i Parking corrispondenti (se non esistono, non verranno inclusi)
        List<Parking> parkings = parkingRepository.findAllById(ids);

        List<ParkingDTO> list = new ArrayList<ParkingDTO>();

        for (Parking parking : parkings) {
            ParkingDTO parkingDTO = new ParkingDTO();
            parkingDTO.setId(parking.getId());
            parkingDTO.setProviderUserId(parking.getProviderUserId());
            parkingDTO.setLatitude(parking.getLatitude());
            parkingDTO.setLongitude(parking.getLongitude());
            parkingDTO.setStartTime(parking.getStartTime());
            parkingDTO.setVehicleType(parking.getVehicleType());
            parkingDTO.setTokenRequested(parking.getTokenRequested());
            parkingDTO.setDetails(parking.getDetails());
            parkingDTO.setStatus(parking.getStatus());
            parkingDTO.setReservationAttemptList(parking.getReservationAttemptList());
            parkingDTO.setIndirizzo(parking.getIndirizzo());
            parkingDTO.setExpirationTime(parking.getExpirationTime());

            list.add(parkingDTO);
        }
        ParkingListDTO listDTO = new ParkingListDTO();
        listDTO.setParkingsList(list);

        return listDTO;


    }


    @RequestMapping(value="/getOwnParkings",
            method=RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getOwnParkings(@RequestHeader("Authorization") String jwtToken) {
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;

        String userIdFromToken;
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }


        List<ParkingDTO> list = new ArrayList<ParkingDTO>();
        List<Parking> parkings = parkingRepository.findByProviderUserId(userIdFromToken);

        for (Parking parking : parkings) {
            ParkingDTO parkingDTO = new ParkingDTO();
            parkingDTO.setId(parking.getId());
            parkingDTO.setProviderUserId(parking.getProviderUserId());
            parkingDTO.setLatitude(parking.getLatitude());
            parkingDTO.setLongitude(parking.getLongitude());
            parkingDTO.setStartTime(parking.getStartTime());
            parkingDTO.setVehicleType(parking.getVehicleType());
            parkingDTO.setTokenRequested(parking.getTokenRequested());
            parkingDTO.setDetails(parking.getDetails());
            parkingDTO.setStatus(parking.getStatus());
            parkingDTO.setReservationAttemptList(parking.getReservationAttemptList());
            parkingDTO.setIndirizzo(parking.getIndirizzo());
            parkingDTO.setExpirationTime(parking.getExpirationTime());



            list.add(parkingDTO);
        }
        ParkingListDTO listDTO = new ParkingListDTO();
        listDTO.setParkingsList(list);

        return ResponseEntity.ok(listDTO);
    }


    @RequestMapping(value="/{id}",
            method=RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getById(@PathVariable String id) {
        Optional<Parking> parking = parkingRepository.findById(id);
        if(parking.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        //al di fuori passo sempre dei DTO
        ParkingDTO parkingDTO = new ParkingDTO();
        parkingDTO.setId(parking.get().getId());
        parkingDTO.setProviderUserId(parking.get().getProviderUserId());
        parkingDTO.setLatitude(parking.get().getLatitude());
        parkingDTO.setLongitude(parking.get().getLongitude());
        parkingDTO.setStartTime(parking.get().getStartTime());
        parkingDTO.setVehicleType(parking.get().getVehicleType());
        parkingDTO.setTokenRequested(parking.get().getTokenRequested());
        parkingDTO.setDetails(parking.get().getDetails());
        parkingDTO.setStatus(parking.get().getStatus());
        parkingDTO.setReservationAttemptList(parking.get().getReservationAttemptList());
        parkingDTO.setIndirizzo(parking.get().getIndirizzo());
        parkingDTO.setExpirationTime(parking.get().getExpirationTime());

        return ResponseEntity.ok(parkingDTO);


    }





    @RequestMapping(value="/insert",
                    method=RequestMethod.POST,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> insert(@RequestBody ParkingDTO parkingDTO,@RequestHeader("Authorization") String token) throws ParkingExistsException {

        //Optional<Parking> existingParking = parkingRepository.findById(parkingDTO.getId());
        Optional<Parking> existingParking= parkingRepository.findByLatitudeAndLongitude(parkingDTO.getLatitude(),parkingDTO.getLongitude());


        String jwtToken = token.substring(7);

        // Verifica e decodifica il token JWT utilizzando il segreto condiviso.
        Date expirationDate = jwtUtilities.extractExpiration(jwtToken);

        if (expirationDate.before(new Date())) {
            // Token scaduto
            return ResponseEntity.badRequest().body("Token scaduto");
        }

        if(!existingParking.isEmpty()){
            return ResponseEntity.badRequest().body("Parking already exists");
        }
        Parking parking = new Parking();

        parking.setProviderUserId(parkingDTO.getProviderUserId());
        parking.setLatitude(parkingDTO.getLatitude());
        parking.setLongitude(parkingDTO.getLongitude());
        parking.setStartTime(parkingDTO.getStartTime());
        parking.setVehicleType(parkingDTO.getVehicleType());
        parking.setTokenRequested(parkingDTO.getTokenRequested());
        parking.setDetails(parkingDTO.getDetails());
        parking.setStatus(ParkingStatus.AVAILABLE);
        parking.setStatus(parkingDTO.getStatus());
        parking.setIndirizzo(parkingDTO.getIndirizzo());

        //l'expiration è lo startTime + 3 giorni
        Instant instant = parking.getStartTime().toInstant().plus(3, ChronoUnit.DAYS);
        parking.setExpirationTime(Date.from(instant));


        List<ReservationAttempt> reservationAttemptList = new ArrayList<>();
        parking.setReservationAttemptList(reservationAttemptList);
        parkingRepository.save(parking);

        //prendo l'id dopo che viene generato
        parkingDTO.setId(parking.getId());

        parkingDTO.setStatus(ParkingStatus.AVAILABLE);

        parkingDTO.setReservationAttemptList(parking.getReservationAttemptList());

        return ResponseEntity.ok(parkingDTO);
    }



    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteParking(
            @PathVariable String id,
            @RequestHeader("Authorization") String token) {

        String jwt = token.startsWith("Bearer ") ? token.substring(7) : token;

        Optional<Parking> optionalParking = parkingRepository.findById(id);

        if (optionalParking.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Parking parking = optionalParking.get();
        String parkingUserId = parking.getProviderUserId();


        String userIdFromToken;
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token non valido");
        }

        // Confronta con providerId nel DTO
        if (!userIdFromToken.equals(parkingUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Non sei autorizzato a eliminare questo parcheggio");
        }




        //se si elimina, manda un messaggio a Booking per far fallire tutte le relative sagas
        List<ReservationAttempt> reservationAttemptList = parking.getReservationAttemptList();
        ParkingDeleteNotification deleteNotification = new ParkingDeleteNotification();
        List<String> listToDelete = new ArrayList<>();
        for(ReservationAttempt attempt : reservationAttemptList){
            listToDelete.add(attempt.getSagaId());
        }
        deleteNotification.setSagaIds(listToDelete);
        //il messaggio lo mando solo dopo l'eliminazione

        try{
            parkingRepository.deleteById(id);
            rabbitTemplate.convertAndSend("saga-topic-exchange", "events.parking.delete", deleteNotification);
            System.out.println("messaggio delete inviato");
            return ResponseEntity.ok().body("Parcheggio eliminato con successo.");

        }catch(Exception e){
            System.out.printf("Error while deleting parking: %s",e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error while deleting parking: " + e.getMessage());
        }


    }

    @PatchMapping("/update")
    public ResponseEntity<?> updateParking(@RequestBody ParkingDTO parkingDTO,  @RequestHeader("Authorization") String token) {
        Optional<Parking> optionalParkingToUpdate = parkingRepository.findById(parkingDTO.getId());

        if(optionalParkingToUpdate.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        Parking parkingToUpdate = optionalParkingToUpdate.get();
        parkingToUpdate.setTokenRequested(parkingDTO.getTokenRequested());
        parkingToUpdate.setDetails(parkingDTO.getDetails());
        parkingToUpdate.setStatus(ParkingStatus.AVAILABLE);
        parkingToUpdate.setStartTime(parkingDTO.getStartTime());
        parkingToUpdate.setVehicleType(parkingDTO.getVehicleType());

        //da inizializzare vuota
        parkingToUpdate.setReservationAttemptList(new ArrayList<>());

        parkingRepository.save(parkingToUpdate);

        return ResponseEntity.ok().body("Parcheggio aggiornato con successo.");
    }

    @RequestMapping(value="/getVehicleTypes",
            method=RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getVehicleTypes(@RequestHeader("Authorization") String token){

        //recupero tutti i possibili VeichleTypes
        List<String> types = Arrays.stream(Parking.VeichleType.values())
                .map(Enum::name)
                .collect(Collectors.toList());

        return ResponseEntity.ok().body(types);
    }
}





