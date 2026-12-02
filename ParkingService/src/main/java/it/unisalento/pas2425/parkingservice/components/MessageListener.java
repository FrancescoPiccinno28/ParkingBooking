package it.unisalento.pas2425.parkingservice.components;

import it.unisalento.pas2425.parkingservice.configuration.RabbitSagaTopicConfig;
import it.unisalento.pas2425.parkingservice.contracts.commands.BlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.ExchangeParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.rollback.RollBackBlockParkingCommand;
import it.unisalento.pas2425.parkingservice.contracts.commands.SagaCompletedCommand;
import it.unisalento.pas2425.parkingservice.contracts.rollback.RollBackCommand;
import it.unisalento.pas2425.parkingservice.repositories.ParkingRepository;
import it.unisalento.pas2425.parkingservice.service.ParkingService;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RabbitListener(queues = RabbitSagaTopicConfig.COMMANDS_PARKING_QUEUE)
public class MessageListener {
    @Autowired
    private final ParkingRepository parkingRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ParkingService parkingService;

    public MessageListener(ParkingRepository parkingRepository) {
        this.parkingRepository = parkingRepository;
    }

    @RabbitHandler
    public void handleBlockParkingCommand(BlockParkingCommand command) {
        parkingService.blockParking(command);
    }

    @RabbitHandler
    public void handleExchangeParking(ExchangeParkingCommand command) {
        System.out.println("ricevuto comando per scambiare il parcheggio");
        parkingService.exchange(command);
    }

    @RabbitHandler
    public void handleSagaCompleted(SagaCompletedCommand cmd){
        System.out.println("la saga è stata completata, pulizia");
        parkingService.cleanReservations(cmd);
    }





    @RabbitHandler
    public void handleRollback(RollBackCommand cmd){
        parkingService.rollback(cmd);
    }




}
