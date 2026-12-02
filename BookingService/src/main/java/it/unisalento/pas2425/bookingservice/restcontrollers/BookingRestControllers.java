package it.unisalento.pas2425.bookingservice.restcontrollers;

import it.unisalento.pas2425.bookingservice.contracts.commands.parking.ExchangeParkingCommand;
import it.unisalento.pas2425.bookingservice.contracts.commands.wallet.AllocateTokenCommand;
import it.unisalento.pas2425.bookingservice.domain.SagaState;
import it.unisalento.pas2425.bookingservice.domain.SagaStatus;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.SagaListDTO;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.SagaStartDTO;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.SagaStateDTO;
import it.unisalento.pas2425.bookingservice.dto.sagaDto.ValidationDTO;
import it.unisalento.pas2425.bookingservice.repositories.SagaStateRepository;
import it.unisalento.pas2425.bookingservice.security.JwtUtilities;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/booking")
public class BookingRestControllers {

    @Autowired
    SagaStateRepository sagaStateRepository;


    private final RabbitTemplate rabbitTemplate;
    @Autowired
    private JwtUtilities jwtUtilities;

    public BookingRestControllers(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RequestMapping(value = "/startSaga",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> startSaga(@RequestBody SagaStartDTO sagaStartDTO) {

        //creiamo l'istanza del processo come sagaState
        SagaState sagaState = new SagaState();
        sagaState.setBuyerId(sagaStartDTO.getBuyerId());
        sagaState.setParkingId(sagaStartDTO.getParkingId());
        sagaState.setAmount(sagaStartDTO.getAmount());
        sagaState.setCreatedAt(new Date());
        sagaState.setUpdatedAt(new Date());
        //saga.set devi inserire da quando parte la prenotazione setStartTime()
        //lo faccio dopo per capire meglio la situazione
        sagaState.setStatus(SagaStatus.STARTED);
        System.out.println("stato dells saga goku:"+sagaState.getStatus());
        sagaStateRepository.save(sagaState);

        //creiamo il primo comando per la catena
        AllocateTokenCommand allocateTokenCommand = new AllocateTokenCommand();

        allocateTokenCommand.setAmount(sagaState.getAmount());
        allocateTokenCommand.setSagaId(sagaState.getId());
        allocateTokenCommand.setBuyerId(sagaState.getBuyerId());

        try{
            rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-wallet.allocateToken", allocateTokenCommand);
        }catch(Exception e){
            //inizializzazione saga fallita
            System.err.println("Errore durante l'inizializzazione della saga: " + e.getMessage());

            sagaState.setStatus(SagaStatus.FAILED);
            sagaState.setMessage("Initial command send failed: " + e.getMessage());
            sagaState.setUpdatedAt(new Date());
            sagaStateRepository.save(sagaState);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to initiate saga: Could not send initial command");
        }

        return ResponseEntity.ok(sagaStartDTO);
    }



    //solo l'amministratore dovrebbe poterla usare
    @RequestMapping(value = "/get",
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getAllSaga() {

        List<SagaStateDTO> list = new ArrayList<SagaStateDTO>();
        List<SagaState> sagas = sagaStateRepository.findAll();

        for(SagaState saga: sagas){
            SagaStateDTO sagaStateDTO = new SagaStateDTO();
            sagaStateDTO.setId(saga.getId());
            sagaStateDTO.setBuyerId(saga.getBuyerId());
            sagaStateDTO.setSellerId(saga.getSellerId());
            sagaStateDTO.setParkingId(saga.getParkingId());
            sagaStateDTO.setStatus(saga.getStatus());
            sagaStateDTO.setUpdatedAt(saga.getUpdatedAt());
            sagaStateDTO.setMessage(saga.getMessage() != null ? saga.getMessage() : "");

            list.add(sagaStateDTO);
        }


        SagaListDTO listDTO = new SagaListDTO();
        listDTO.setSagaStateList(list);

        return ResponseEntity.ok(listDTO);

    }

    @RequestMapping(value = "/buyerArrived",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> buyerArrived(@RequestHeader("Authorization") String jwtToken,@RequestBody ValidationDTO validationDTO) {
        //suppongo che il front-end faccia la chiamata avendo già i dati

        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token jwt non valido");
        }

        String sagaId=validationDTO.getSagaId();

        System.out.println("sagaId:"+sagaId);
        Optional<SagaState> optionalSaga = sagaStateRepository.findById(sagaId);
        if(optionalSaga.isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Saga not found");
        }
        SagaState saga = optionalSaga.get();
        saga.setMessage("Buyer arrived successfully, waiting for seller confirmation");
        saga.setStatus(SagaStatus.WAITING_FOR_SELLER_VALIDATION);
        saga.setUpdatedAt(new Date());
        sagaStateRepository.save(saga);

        return ResponseEntity.ok("Buyer {"+userIdFromToken+"}arrived successfully, waiting for seller confirmation");
    }

    @RequestMapping(value = "/sellerValidation",
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE
    )    public ResponseEntity<?> sellerValidation(@RequestHeader("Authorization") String jwtToken,@RequestBody ValidationDTO validationDTO) {



        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token jwt non valido");
        }

        String sagaId=validationDTO.getSagaId();

        //se l'utente ha già validato un altro utente, deve aspettare ormai la transazione sta andando e non può
        //validare un altro utente
        Optional<SagaState> optionalSaga = sagaStateRepository.findById(sagaId);
        if(optionalSaga.isEmpty()){return  ResponseEntity.status(HttpStatus.NOT_FOUND).body("Saga not found");}
        SagaState saga = optionalSaga.get();
        if(saga.getStatus()!=SagaStatus.WAITING_FOR_SELLER_VALIDATION){
            //o starà in pending token exchange o pending wallet exchange
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    "Seller validation failed: another user has already been validated, " + "transaction in progress"
            );
        }


        saga.setMessage("Seller validation completed successfully");
        saga.setStatus(SagaStatus.PARKING_EXCHANGE_PENDING);
        saga.setUpdatedAt(new Date());
        sagaStateRepository.save(saga);

        ExchangeParkingCommand cmd = new ExchangeParkingCommand();
        cmd.setParkingId(saga.getParkingId());
        cmd.setBuyerId(saga.getBuyerId());
        cmd.setSagaId(sagaId);


        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-parking.exchangeParking",cmd);
        return ResponseEntity.ok("Seller validation completed successfully");
    }




    @GetMapping("/getActiveSagas")
    public ResponseEntity<?> getActiveSagas(@RequestHeader("Authorization") String jwtToken) {

        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token jwt non valido");
        }


        List<SagaStateDTO> list = new ArrayList<>();
        //trova tutti i sagas attivi per un utente
        List<SagaState> sagaStates = sagaStateRepository.
                findAllByBuyerIdExcludingFailedAndCompleted(userIdFromToken);

        for(SagaState s: sagaStates){
            SagaStateDTO sagaStateDTO = new SagaStateDTO();
            // sagaStateDTO.setId(s.getId()); forse non c'è bisogno di passarlo
            sagaStateDTO.setMessage(s.getMessage());
            sagaStateDTO.setParkingId(s.getParkingId());
            sagaStateDTO.setStatus(s.getStatus());
            sagaStateDTO.setUpdatedAt(s.getUpdatedAt());


            list.add(sagaStateDTO);
        }


        SagaListDTO listDTO = new SagaListDTO();
        listDTO.setSagaStateList(list);

        return ResponseEntity.ok(listDTO);
    }


    @GetMapping("/getSagasForParking/{id}")
    public ResponseEntity<?> getSagasForParking(@RequestHeader("Authorization") String jwtToken,@PathVariable String id) {

        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        //User non valido
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token jwt non valido");
        }






            List<SagaStateDTO> list = new ArrayList<>();
            //trova tutti i sagas attivi per un utente
            List<SagaState> sagaStates = sagaStateRepository.
                    findAllByParkingIdExcludingFailedAndCompleted(id);

            for (SagaState s : sagaStates) {
                if (s.getBuyerId().equals(userIdFromToken)) {
                    SagaStateDTO sagaStateDTO = new SagaStateDTO();
                    sagaStateDTO.setMessage(s.getMessage());
                    sagaStateDTO.setBuyerId(s.getBuyerId());
                    sagaStateDTO.setParkingId(s.getParkingId());
                    sagaStateDTO.setStatus(s.getStatus());
                    sagaStateDTO.setUpdatedAt(s.getUpdatedAt());


                    list.add(sagaStateDTO);

                    //se è il buyer dovrebbe avere un'unica prenotazione
                    break;
                }
                else {
                    SagaStateDTO sagaStateDTO = new SagaStateDTO();
                    // sagaStateDTO.setId(s.getId()); forse non c'è bisogno di passarlo
                    sagaStateDTO.setMessage(s.getMessage());
                    sagaStateDTO.setBuyerId(s.getBuyerId());
                    sagaStateDTO.setParkingId(s.getParkingId());
                    sagaStateDTO.setStatus(s.getStatus());
                    sagaStateDTO.setUpdatedAt(s.getUpdatedAt());


                    list.add(sagaStateDTO);
                }

            }



        SagaListDTO listDTO = new SagaListDTO();
        listDTO.setSagaStateList(list);

        return ResponseEntity.ok(listDTO);
    }

}