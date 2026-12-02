package it.unisalento.pas2425.parkingservice.service;

import it.unisalento.pas2425.parkingservice.contracts.commands.BlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.ExchangeParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.rollback.ResetCommandParking;
import it.unisalento.pas2425.parkingservice.contracts.rollback.RollBackBlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.SagaCompletedCommand;
import it.unisalento.pas2425.parkingservice.contracts.events.BlockParkingEvent;
import it.unisalento.pas2425.parkingservice.contracts.events.ExchangeParkingEvent;
import it.unisalento.pas2425.parkingservice.contracts.rollback.RollBackCommand;
import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.ParkingStatus;
import it.unisalento.pas2425.parkingservice.domain.ReservationAttempt;
import it.unisalento.pas2425.parkingservice.repositories.ParkingRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class ParkingService {

    @Autowired
    private ParkingRepository parkingRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;


    public void rollback(RollBackCommand cmd){
        if(cmd instanceof RollBackBlockParkingCommand){
            //
        }else if(cmd instanceof ResetCommandParking){
            rollbackReset((ResetCommandParking) cmd);
        }

    }

    public void rollbackReset(ResetCommandParking command){
        Parking parking=parkingRepository.findById(command.getSellerId()).
                orElseThrow(() -> new RuntimeException("Parking not found"));

        parking.getReservationAttemptList()
                .removeIf(ra -> ra.getSagaId().equals(command.getSagaId()));


        if(parking.getReservationAttemptList().size()>0){
            parking.setStatus(ParkingStatus.RESERVED);
        }else{
            parking.setStatus(ParkingStatus.AVAILABLE);
        }

        parking.setProviderUserId(command.getSellerId());
        parking.setStartTime(command.getOriginalStartTime());

        parkingRepository.save(parking);

    }

    public void blockParking(BlockParkingCommand command){


        System.out.printf("ricevuto comando per bloccare il parcheggio");

        BlockParkingEvent event = new BlockParkingEvent();
        event.setParkingId(command.getParkingId());
        event.setBuyerId(command.getBuyerId());
        event.setSagaId(command.getSagaId());

        String sellerId;

        if (parkingRepository.findById(command.getParkingId()).isEmpty()) {
            //l'id passato dal comando non corrisponde a nessun wallet
            event.setStatusCode(1);
            event.setMessage("Parcheggio non trovato");
            //invio evento
            System.out.println("invio fallimento");
            rabbitTemplate.convertAndSend("saga-topic-exchange", "events.parking.blockParking", event);
            return;
        }
        if (parkingRepository.findById(command.getParkingId()).get().getProviderUserId().equals(command.getBuyerId())) {
            event.setStatusCode(1);
            event.setMessage("Operazione invalida: compratore e venditore coincidono");
            System.out.println("invio fallimento");
            rabbitTemplate.convertAndSend("saga-topic-exchange", "events.parking.blockParking", event);

        }
        Parking parking = parkingRepository.findById(command.getParkingId()).get();
        if (parking.getStatus() == ParkingStatus.OCCUPIED) {
            event.setStatusCode(1);
            event.setMessage("Parcheggio occupato");
            System.out.println("invio fallimento");
            sellerId = parkingRepository.findById(command.getParkingId()).get().getProviderUserId();
            event.setSellerId(sellerId);

        } else {

            if (parking.getStatus() == ParkingStatus.AVAILABLE) {
                parking.setStatus(ParkingStatus.RESERVED);
            }

            ReservationAttempt reservationAttempt = new ReservationAttempt();
            reservationAttempt.setSagaId(command.getSagaId());
            reservationAttempt.setCreatedAt(Instant.now());
            reservationAttempt.setBuyerId(command.getBuyerId());

            List<ReservationAttempt> list = parking.getReservationAttemptList();
            list.add(reservationAttempt);
            parking.setReservationAttemptList(list);

            sellerId = parkingRepository.findById(command.getParkingId()).get().getProviderUserId();
            event.setStatusCode(0);
            event.setSellerId(sellerId);
            event.setLatitude(parking.getLatitude());
            event.setLongitude(parking.getLongitude());

            parkingRepository.save(parking);
        }
        System.out.println("invio successo");
        rabbitTemplate.convertAndSend("saga-topic-exchange", "events.parking.blockParking", event);
  }

    public void exchange(ExchangeParkingCommand command){
        Optional<Parking> optionalParking = parkingRepository.findById(command.getParkingId());
        if(optionalParking.isEmpty()){
            throw new NoSuchElementException("Parcheggio non trovato");
        }
        Parking parking = optionalParking.get();
        ExchangeParkingEvent event = new ExchangeParkingEvent();
        event.setParkingId(command.getParkingId());
        event.setSagaId(command.getSagaId());

        Date now = new Date();

        if(parking.getStatus() == ParkingStatus.OCCUPIED){
            //necessita di rollback?
            //ragionaci dopo che hai fatto la logica per scambiarli
            event.setStatusCode(1);
            event.setMessage("Il parcheggio è già stato occupato");


        }else if(!parking.getStartTime().before(now)) {
            //non c'è bisogno di fare rollback, basta aspettare, gli utenti rifaranno la validazione)
            event.setStatusCode(2);
            event.setMessage("Il parcheggio non è ancora disponibile allo scambio, aspetta ulteriormente");

        }else{
            parking.setStatus(ParkingStatus.OCCUPIED);
            parking.setProviderUserId(command.getBuyerId());

            //fallo dopo perchè magari il wallet non va a buon fine
            //parking.setReservationAttemptList(new java.util.ArrayList<>());

            //il parcheggio è occupato e sarà il nuovo seller a dire quando tornerà disponibile
            parking.setStartTime(null);

            parkingRepository.save(parking);

            event.setStatusCode(0);
            event.setMessage("Parcheggio scambiato con successo");
        }
        rabbitTemplate.convertAndSend("saga-topic-exchange", "events.parking.exchangeParking", event);
    }

    public void cleanReservations(SagaCompletedCommand command){

        Parking parking = parkingRepository.findById(command.getParkingId()).get();

        parking.setReservationAttemptList(new ArrayList<>());

        parkingRepository.save(parking);

    }

}
