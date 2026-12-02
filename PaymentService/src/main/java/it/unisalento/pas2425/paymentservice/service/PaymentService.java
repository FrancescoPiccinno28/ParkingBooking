package it.unisalento.pas2425.paymentservice.service;

import it.unisalento.pas2425.paymentservice.contracts.PaymentEventDTO;
import it.unisalento.pas2425.paymentservice.domain.PaymentConfiguration;
import it.unisalento.pas2425.paymentservice.domain.PaymentPurpose;
import it.unisalento.pas2425.paymentservice.domain.Transaction;
import it.unisalento.pas2425.paymentservice.domain.TransactionStatus;
import it.unisalento.pas2425.paymentservice.repositories.PaymentConfigurationRepository;
import it.unisalento.pas2425.paymentservice.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
public class PaymentService {

    private final TransactionRepository transactionRepository;

    @Autowired
    private  PaymentConfigurationRepository paymentConfigurationRepository;

    public PaymentService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void managePaymentEvent(PaymentEventDTO event){
        Optional<Transaction> optionalTransaction =  transactionRepository.findById(event.getTransactionId());
        if(optionalTransaction.isEmpty()){
            throw new IllegalArgumentException("Transaction not found");
        }
        Transaction transaction = optionalTransaction.get();
        if(event.getStatusCode()==1){
            //operazione fallita
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setUpdatedAt(new Date());

            //logica per fare un rollback della transazione, se era una di Payment, e ricaricare i soldi
            //sulla carta, per farlo serve provider Esterno
            transactionRepository.save(transaction);


        }else if(event.getStatusCode()==0){
            //operazione riuscita

            transaction.setStatus(TransactionStatus.COMPLETED);
            transaction.setUpdatedAt(new Date());

            //creo la transazione per l'admin e la salvo
            Transaction adminProfitTransaction = new Transaction();
            adminProfitTransaction.setPurpose(PaymentPurpose.ADMIN_PROFIT);

            Date now = new Date();
            adminProfitTransaction.setAmount(event.getAdminAmount());
            adminProfitTransaction.setUpdatedAt(now);
            adminProfitTransaction.setUpdatedAt(now);
            adminProfitTransaction.setStatus(TransactionStatus.COMPLETED);
            adminProfitTransaction.setUserId(event.getAdminId());

            System.out.println(adminProfitTransaction);
            System.out.println("adminProfitTransaction:\n"+adminProfitTransaction.getUserId()+"\n"+adminProfitTransaction.getPurpose()+"\n"+adminProfitTransaction.getAmount()
            +"\n"+adminProfitTransaction.getUpdatedAt());

            transactionRepository.save(adminProfitTransaction);
            transactionRepository.save(transaction);
        }
    }
}
