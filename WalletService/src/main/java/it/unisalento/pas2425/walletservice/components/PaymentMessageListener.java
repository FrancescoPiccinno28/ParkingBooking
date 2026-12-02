package it.unisalento.pas2425.walletservice.components;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unisalento.pas2425.walletservice.configuration.RabbitPaymentConfig;
import it.unisalento.pas2425.walletservice.configuration.RabbitSagaTopicConfig;
import it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentMessageDTO;
import it.unisalento.pas2425.walletservice.domain.paymentdomain.PaymentPurpose;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import it.unisalento.pas2425.walletservice.service.WalletPaymentService;
import it.unisalento.pas2425.walletservice.service.WalletSagaService;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RabbitListener(queues = RabbitPaymentConfig.PAYMENT_COMMAND_QUEUE_NAME,
//serve per usare il containerFactory che ho definito in payment
containerFactory = "paymentListenerFactory")
public class PaymentMessageListener {


    @Autowired
    private WalletPaymentService walletPaymentService;


    @RabbitHandler
    public void handlePayment(PaymentMessageDTO command) throws JsonProcessingException {

        walletPaymentService.manageFund(command);

    }


}

