package it.unisalento.pas2425.walletservice.components;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.walletservice.configuration.RabbitSagaTopicConfig;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.AllocateTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.ExchangeTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.RollBackCommand;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import it.unisalento.pas2425.walletservice.service.WalletSagaService;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RabbitListener(queues = RabbitSagaTopicConfig.COMMANDS_WALLET_QUEUE,
containerFactory = "sagaListenerFactory")
public class SagaMessageListener {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private WalletSagaService walletSagaService;


//    @RabbitListener(queues = RabbitSagaTopicConfig.COMMANDS_WALLET_QUEUE)
//    public void receiveMessage(Message message, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
//

    /// /        System.out.println("Messaggio ricevuto: " + message);
    /// /        System.out.println("Fornito su routing key: " + routingKey);
    /// /
    /// /        String json = new String(message.getBody(), StandardCharsets.UTF_8);
    /// /        ObjectMapper objectMapper = new ObjectMapper();
    /// /
    /// /
    /// /        try {
    /// /            if(routingKey.equals("commands-wallet.allocateToken")){
    /// /                AllocateTokenCommand cmd = objectMapper.readValue(json, AllocateTokenCommand.class);
    /// /                walletService.allocateToken(cmd);
    /// /            }
    /// /
    /// /
    /// /        } catch (JsonProcessingException e) {
    /// /            throw new RuntimeException(e);
    /// /        }
//
//
//
//
//        //smista alle varie funzioni in WalletService
//
//
//
//
//    }

    @RabbitHandler
    public void handleRollBack(RollBackCommand command) throws JsonProcessingException {
        System.out.println("sei dentro handleRollBack in MessageListener");
        walletSagaService.rollBack(command);
    }


    @RabbitHandler
    public void handleAllocateTokenCommand(AllocateTokenCommand cmd) throws JsonProcessingException {
        System.out.println("sei dentro handleAllocateTokenCommand in MessageListener");
        walletSagaService.allocateToken(cmd);
    }

    @RabbitHandler
    public void handleExchangeTokenCommand(ExchangeTokenCommand cmd) throws JsonProcessingException {
        System.out.println("sei dentro handleExchangeTokenCommand in MessageListener");
        walletSagaService.exchangeToken(cmd);
    }




}

