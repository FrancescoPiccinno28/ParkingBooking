package it.unisalento.pas2425.paymentservice.components;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.unisalento.pas2425.paymentservice.configuration.RabbitConfig;
import it.unisalento.pas2425.paymentservice.contracts.PaymentEventDTO;
import it.unisalento.pas2425.paymentservice.service.PaymentService;
import it.unisalento.pas2425.paymentservice.contracts.PaymentMessageDTO;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RabbitListener(queues = RabbitConfig.PAYMENT_EVENT_QUEUE_NAME)
public class PaymentMessageListener {


    @Autowired
    private PaymentService paymentService;


    @RabbitHandler
    public void handlePaymentEvent(PaymentEventDTO event) throws JsonProcessingException {
        System.out.println("arrivato paymentEvent");
        paymentService.managePaymentEvent(event);
    }

}

