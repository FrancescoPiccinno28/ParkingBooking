package it.unisalento.pas2425.bookingservice.service;

import it.unisalento.pas2425.bookingservice.contracts.commands.RollBackCommand;
import it.unisalento.pas2425.bookingservice.contracts.commands.parking.SagaCompletedCommand;
import it.unisalento.pas2425.bookingservice.contracts.commands.rollback.*;
import it.unisalento.pas2425.bookingservice.contracts.commands.parking.BlockParkingCommand;
import it.unisalento.pas2425.bookingservice.contracts.commands.wallet.ExchangeTokenCommand;
import it.unisalento.pas2425.bookingservice.contracts.events.Event;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.BlockParkingEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ExchangeParkingEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.parking.ParkingDeleteNotification;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.ExchangeTokenEvent;
import it.unisalento.pas2425.bookingservice.contracts.events.wallet.TokenAllocationEvent;
import it.unisalento.pas2425.bookingservice.domain.Reservation;
import it.unisalento.pas2425.bookingservice.domain.SagaState;
import it.unisalento.pas2425.bookingservice.domain.SagaStatus;
import it.unisalento.pas2425.bookingservice.repositories.ReservationRepository;
import it.unisalento.pas2425.bookingservice.repositories.SagaStateRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private SagaStateRepository sagaStateRepository;

    @Autowired
    private ReservationRepository reservationRepository;



    public void rollBack(Event event){
        if(event instanceof BlockParkingEvent){
            //il rollback parte da blockParking che fallisce e vuole aggiustare i token allocati nel wallet
            rollBackTokenAllocation(event);
        }else if(event instanceof ExchangeTokenEvent){
            //lo scambio di token è fallito, rimuovo l'elemento dalla saga e faccio rollBack alla situazione iniziale
            rollBackExchangeToken(event);

        }


    }


    public void rollBackTokenAllocation(Event event){
        System.out.println("siamo dentro rollBackTokenAllocation");
//
//        TokenAllocationEvent event = (TokenAllocationEvent) e;
//        SagaState sagaState=sagaStateRepository.findById(event.getSagaId()).get();
//        sagaState.setUpdatedAt(new Date());
//        sagaState.setStatus(SagaStatus.FAILED);
//        sagaState.setMessage("Parking blocking operation failed: "+ event.getMessage());
//        sagaStateRepository.save(sagaState);
//
//        RollBackWalletCommand command = new RollBackWalletCommand();
//        command.setAmount(sagaState.getAmount());
//        command.setBuyerId(sagaState.getBuyerId());
//        command.setSagaId(sagaState.getId());
//        command.setFailureReason("Parking blocking operation failed: "+ event.getMessage());
//
//
//        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-wallet.rollBack", command);

        SagaState sagaState= sagaStateRepository.findById(event.getSagaId()).get();
        sagaState.setUpdatedAt(new Date());
        sagaState.setStatus(SagaStatus.FAILED);
        sagaState.setMessage("Parking blocking operation failed: "+ event.getMessage());
        sagaStateRepository.save(sagaState);

        TokenAllocationRollBackCommand command = new TokenAllocationRollBackCommand();
        command.setAmount(sagaState.getAmount());
        command.setBuyerId(sagaState.getBuyerId());
        command.setSagaId(sagaState.getId());
        command.setMessage("Parking blocking operation failed: "+ event.getMessage());
        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-wallet.rollBack", command);
    }



    public void rollBackExchangeToken(Event event){
        SagaState sagaState = sagaStateRepository.findById(event.getSagaId()).get();
        sagaState.setUpdatedAt(new Date());
        sagaState.setStatus(SagaStatus.FAILED);
        sagaState.setMessage("Exchange token operation failed: "+ event.getMessage());
        sagaStateRepository.save(sagaState);


//        TokenExchangeRollBackCommand command = new TokenExchangeRollBackCommand();
//        command.setSagaId(sagaState.getId());
//        command.setMessage(sagaState.getMessage());
//        command.setBuyerId(sagaState.getBuyerId());

        ResetCommandWallet commandWallet = new ResetCommandWallet();
        ResetCommandParking commandParking = new ResetCommandParking();
        commandWallet.setBuyerId(sagaState.getBuyerId());
        commandWallet.setSagaId(sagaState.getId());
        commandWallet.setMessage(sagaState.getMessage());

        commandParking.setMessage(sagaState.getMessage());
        commandParking.setParkingId(sagaState.getParkingId());
        commandParking.setSagaId(sagaState.getId());
        commandParking.setSellerId(sagaState.getSellerId());
        commandParking.setOriginalStartTime(sagaState.getOriginalStartTime());

        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-wallet.rollBackReset",commandWallet);
        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-parking.rollBackReset", commandParking);


    }


//    public void rollBackExchangeParking(String sagaId){
//        System.out.println("siamo dentro rollBackExchangeParking");
//
//        SagaState sagaState =  sagaStateRepository.findById(sagaId).get();
//        sagaState.setUpdatedAt(new Date());
//        sagaState.setStatus(SagaStatus.FAILED);
//        sagaState.setMessage("Exchange parking operation failed");
//        sagaStateRepository.save(sagaState);
//
//        RollBackBlockParkingCommand command = new RollBackBlockParkingCommand();
//        command.setParkingId(sagaState.getParkingId());
//        command.setBuyerId(sagaState.getBuyerId());
//        command.setSagaId(sagaId);
//        command.setMessage(sagaState.getMessage());
//
//        //invio rollback per il blockParking
//        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-parking.rollBackBlockParking", command);
//    }


    public void startParkingBlocking(String sagaId){
        System.out.println("siamo dentro il metodo startParkingBlocking");

        SagaState sagaState = sagaStateRepository.findById(sagaId).get();
        sagaState.setUpdatedAt(new Date());
        sagaState.setStatus(SagaStatus.PENDING_PARKING_BLOCK);

        BlockParkingCommand command = new BlockParkingCommand();
        command.setParkingId(sagaState.getParkingId());
        command.setBuyerId(sagaState.getBuyerId());
        command.setSagaId(sagaId);

        sagaStateRepository.save(sagaState);

        rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-parking.blockParking", command);
    }

    public void manageTokenAllocationEvent(TokenAllocationEvent event){
        System.out.println("ricevuto messaggio con l'evento di tokenAllocation");

        if(event.getStatusCode()!=0){
            //fallimento
            SagaState sagaState = sagaStateRepository.findById(event.getSagaId()).get();
            sagaState.setUpdatedAt(new Date());
            sagaState.setStatus(SagaStatus.FAILED);
            sagaState.setMessage("Token allocation failed: " + event.getMessage());
            sagaStateRepository.save(sagaState);
        }else{
            System.out.println("iniziamo secondo step saga");
            startParkingBlocking(event.getSagaId());
        }
    }


    public void manageBlockParkingEvent(BlockParkingEvent event){
        System.out.println("sono dentro manageBlockParkingEvent");
        if(event.getStatusCode()!=0){
            //fallimento

            rollBack(event);
        }else{
            //successo

            SagaState saga = sagaStateRepository.findById(event.getSagaId()).get();
            System.out.println("sono dentro manageParkingSuccess");
            saga.setUpdatedAt(new Date());
            saga.setStatus(SagaStatus.WAITING_FOR_BUYER_ARRIVAL);
            saga.setOriginalStartTime(event.getOriginalStartTime());
            saga.setMessage("Parking blocked successfully, waiting for buyer arrival");
            saga.setSellerId(event.getSellerId());
            saga.setLatitude(event.getLatitude());
            saga.setLongitude(event.getLongitude());
            sagaStateRepository.save(saga);
        }
    }


    public void manageExchangeParkingEvent(ExchangeParkingEvent event){

        Optional<SagaState> optionalSaga = sagaStateRepository.findById(event.getSagaId());
        if(optionalSaga.isEmpty()){
            throw new IllegalArgumentException("Saga not found");
        }
        SagaState saga = optionalSaga.get();


        saga.setUpdatedAt(new Date());
        if(event.getStatusCode()==1){
            //il parcheggio è già stato occupato da un altro utente
            saga.setMessage("Operazione fallita: il parcheggio è già stato occupato");
            saga.setStatus(SagaStatus.FAILED);


        }else if(event.getStatusCode()==2){
            //il parcheggio non è ancora disponibile allo scambio
            saga.setMessage("Non è ancora disponibile il parcheggio, ritenta più tardi");

            //riporto alla condizione precedente
            saga.setStatus(SagaStatus.WAITING_FOR_BUYER_ARRIVAL);
            System.out.println(saga.getMessage());


        }else if (event.getStatusCode() != 0) {
            saga.setMessage("Unknown Operation Status Code: " + event.getStatusCode());


        } else{
            System.out.println("procedendo");
            saga.setStatus(SagaStatus.TOKEN_EXCHANGE_PENDING);
            saga.setUpdatedAt(new Date());

            ExchangeTokenCommand command = new ExchangeTokenCommand();
            command.setSellerId(saga.getSellerId());
            command.setBuyerId(saga.getBuyerId());
            command.setAmount(saga.getAmount());
            command.setSagaId(saga.getId());

            rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-wallet.exchangeToken",command );
        }

        sagaStateRepository.save(saga);
    }

    public void manageExchangeTokenEvent(ExchangeTokenEvent event){
        System.out.println("ricevuto messaggio con l'evento di exchangeToken");

        SagaState sagaState = sagaStateRepository.findById(event.getSagaId()).get();
        sagaState.setUpdatedAt(new Date());

        if(event.getStatusCode()!=0){
            System.out.println("Fallimento");
            sagaState.setStatus(SagaStatus.FAILED);
            sagaState.setMessage(event.getMessage());


            //si deve fare un rollBack, si annulla tutto.
            //si potrebbe tornare alla fase 3, ma logica più complessa, tanto per l'utente avviene tutto in pochi
            //secondi, volendo può rifare lo startSaga dall'inizio


            //così però devo per forza fare una chiamata fallimentare per farmi ridare i token
            //mentre invece appena uno arriva, i token di tutti gli altri vengono ridistribuiti
            //rollBack(event);


        }else {
            sagaState.setStatus(SagaStatus.COMPLETED);
            sagaState.setMessage(event.getMessage());
            Date startTime =new Date();
            System.out.println("orario startTime in exchangeToken:"+startTime);

            Reservation reservation = new Reservation();
            reservation.setBuyerId(sagaState.getBuyerId());
            reservation.setCreatedAt(sagaState.getUpdatedAt());
            reservation.setParkingId(sagaState.getParkingId());
            reservation.setStartTime(startTime);       //è l'orario della finalizzazione dell'operazione
            reservation.setCreatedAt(new Date());
            reservation.setSagaId(sagaState.getId());
            reservation.setTransactionId(event.getTransactionId());
            reservation.setTokenUsed(event.getTokenUsed());
            reservation.setLatitude(sagaState.getLatitude());
            reservation.setLongitude(sagaState.getLongitude());

            reservationRepository.save(reservation);



            SagaCompletedCommand cmd = new SagaCompletedCommand();
            cmd.setParkingId(sagaState.getId());
            cmd.setParkingId(sagaState.getParkingId());

            //tutti i saga che devono fallire perchè qualcuno è già arrivato
            List<SagaState> failedRelativeSagas = sagaStateRepository.findByParkingIdAndIdNot(sagaState.getParkingId(),sagaState.getId());
            for(SagaState failedSaga: failedRelativeSagas){
                failedSaga.setStatus(SagaStatus.FAILED);
                failedSaga.setMessage("Another buyer has arrived earlier, the booking has been cancelled");
                failedSaga.setUpdatedAt(new Date());





                sagaStateRepository.save(failedSaga);
                //rollback
                //per sistemare tutti gli altri wallet
                event.setMessage(failedSaga.getMessage());
                event.setStatusCode(1);
                event.setSagaId(failedSaga.getId());
                rollBack(event);
            }

            //notifica per ripulire le prenotazioni in parking
            rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-parking.sagaCompleted",cmd);




        }
        sagaStateRepository.save(sagaState);
    }



    public void manageParkingDeletion(ParkingDeleteNotification notification){


        //fa fallire gli id che trova nell'evento
        for(String sagaId : notification.getSagaIds()){
            Optional<SagaState> optionalSaga = sagaStateRepository.findById(sagaId);
            if(optionalSaga.isPresent()){
                SagaState saga = optionalSaga.get();
                saga.setUpdatedAt(new Date());
                saga.setStatus(SagaStatus.FAILED);
                saga.setMessage("parking has been deleted by provider");
                sagaStateRepository.save(saga);
            }
        }


        //manda un messaggio a wallet per eliminare i tocken bloccati relativi a quel parcheggio
        for (String sagaId : notification.getSagaIds()){
            TokenAllocationRollBackCommand command = new TokenAllocationRollBackCommand();
            command.setSagaId(sagaId);
            rabbitTemplate.convertAndSend("saga-topic-exchange", "commands-wallet.rollBack", command);
        }


    }
}
