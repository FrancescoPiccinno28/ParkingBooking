package it.unisalento.pas2425.walletservice.service;

import it.unisalento.pas2425.walletservice.configuration.RabbitPaymentConfig;
import it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentEventDTO;
import it.unisalento.pas2425.walletservice.contracts.paymentcontracts.PaymentMessageDTO;
import it.unisalento.pas2425.walletservice.domain.AdminWallet;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.domain.paymentdomain.PaymentPurpose;
import it.unisalento.pas2425.walletservice.repositories.AdminWalletRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class WalletPaymentService {

    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    @Qualifier("paymentRabbitTemplate")
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private AdminWalletRepository adminWalletRepository;


    //aggiunge o rimuove fondi nel wallet
    public void manageFund(PaymentMessageDTO cmd){
        PaymentEventDTO event = new PaymentEventDTO();
        event.setTransactionId(cmd.getTransactionId());
        event.setPurpose(cmd.getPaymentPurpose());

        String userId = cmd.getUserId();

        System.out.println(cmd.getPaymentPurpose());

        if(walletRepository.findByIdUser(userId).isEmpty()){
            event.setStatusCode(1);
            event.setMessage("Invalid operation: wallet not found");

        }else{

            Wallet wallet = walletRepository
                    .findByIdUser(userId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Wallet non trovato per userId=" + userId
                    ));
            if(cmd.getPaymentPurpose().equals(PaymentPurpose.PAYMENT)){
                // logica per dare i fondi al conto dell'admin come token o come euro da payment
                double adminAmount = cmd.getAmount() * cmd.getAdminPercentage();

                Optional<AdminWallet> adminWalletOptionalDocument = adminWalletRepository.findById("singletonAdminWalletDocument");
                System.out.println("trovato:"+adminWalletOptionalDocument.isPresent());


                if(adminWalletOptionalDocument.isPresent()){
                    Optional<Wallet> adminWalletOptional = walletRepository.findById(adminWalletOptionalDocument.get().getAdminWalletId());
                    if(adminWalletOptional.isPresent()){
                        Wallet adminWallet = adminWalletOptional.get();
                        adminWallet.setToken(adminWallet.getToken() + adminAmount);

                        walletRepository.save(adminWallet);


                        event.setAdminAmount(adminAmount);
                        event.setAdminId(adminWallet.getIdUser());
                    }

                }


                //aggiunge i fondi al wallet
                wallet.setToken(wallet.getToken() + (cmd.getAmount() - adminAmount));


            }else if(cmd.getPaymentPurpose().equals(PaymentPurpose.WITHDRAW)){
                wallet.setToken(wallet.getToken() - cmd.getAmount());
            }
            walletRepository.save(wallet);
            event.setStatusCode(0);

            event.setMessage("Funds managed successfully");

        }
        rabbitTemplate.convertAndSend(RabbitPaymentConfig.PAYMENT_EVENT_QUEUE_NAME,event);
    }
}
