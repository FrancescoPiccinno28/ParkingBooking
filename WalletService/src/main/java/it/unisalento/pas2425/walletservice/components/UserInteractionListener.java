package it.unisalento.pas2425.walletservice.components;

import it.unisalento.pas2425.walletservice.configuration.RabbitUserInteractionConfig;
import it.unisalento.pas2425.walletservice.service.WalletUserInteractionService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class UserInteractionListener {

    private final WalletUserInteractionService walletUserInteractionService;

    public UserInteractionListener(WalletUserInteractionService walletUserInteractionService) {
        this.walletUserInteractionService = walletUserInteractionService;
    }

    @RabbitListener(
            queues = RabbitUserInteractionConfig.INTERACTION_QUEUE,
            containerFactory = "userInteractionListenerFactory"
    )
    public void onUserInteraction(@Payload String payload, Message message) {

        String raw = payload.toString();        // "\"684c4df1b373691fc399e63b\""
        String id  = raw.replaceAll("^\"|\"$", "");

        System.out.println("Received user interaction message"+id);
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        System.out.println("routing key: "+routingKey);



        switch (routingKey) {
            case RabbitUserInteractionConfig.ROUTING_ADMIN_UPDATE:

                walletUserInteractionService.updateWalletAdmin(id);
                break;

            case RabbitUserInteractionConfig.ROUTING_CREATE_WALLET:

                walletUserInteractionService.createWalletForUser(id);
                break;

            default:
                System.out.printf("Routing key non gestita: %s%n", routingKey);
        }
    }
}