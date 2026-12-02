package it.unisalento.pas2425.paymentservice.restcontrollers;

import it.unisalento.pas2425.paymentservice.configuration.RabbitConfig;
import it.unisalento.pas2425.paymentservice.domain.*;
import it.unisalento.pas2425.paymentservice.contracts.PaymentMessageDTO;
import it.unisalento.pas2425.paymentservice.dto.TransactionDTO;
import it.unisalento.pas2425.paymentservice.dto.TransactionListDTO;
import it.unisalento.pas2425.paymentservice.repositories.CardRepository;
import it.unisalento.pas2425.paymentservice.repositories.PaymentConfigurationRepository;
import it.unisalento.pas2425.paymentservice.repositories.TransactionRepository;
import it.unisalento.pas2425.paymentservice.security.JwtUtilities;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payment/transaction")
public class TransactionRestController {

    @Autowired
    private JwtUtilities jwtUtilities;


    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private PaymentConfigurationRepository paymentConfigurationRepository;

    @GetMapping("/get")
    public ResponseEntity<?> getAll( @RequestHeader("Authorization") String jwtToken) {
        System.out.println("è arrivata la richiesta di transaction/get");
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));


        List<Transaction> transactions = transactionRepository.findByUserIdAndPurposeNot(userIdFromToken,PaymentPurpose.ADMIN_PROFIT);
        if(transactions.isEmpty()){

            TransactionListDTO transactionListDTO = new TransactionListDTO();

            //la chiamata comunque funziona, semplicemente non sono state fatte transazioni
            transactionListDTO.setTransactionList(new ArrayList<>());
            return ResponseEntity.ok(transactionListDTO);
        }

        List<TransactionDTO> list = new ArrayList<TransactionDTO>();

        for(Transaction tr: transactions){
            TransactionDTO transactionDTO = new TransactionDTO();
            transactionDTO.setId(tr.getId());
            transactionDTO.setStatus(tr.getStatus());
            transactionDTO.setAmount(tr.getAmount());
            transactionDTO.setCardId(tr.getCardId());
            transactionDTO.setCreatedAt(tr.getCreatedAt());
            transactionDTO.setUpdatedAt(tr.getUpdatedAt());
            transactionDTO.setPurpose(tr.getPurpose());


            //recupero cardNumber da cardId
            Optional<Card> card = cardRepository.findById(tr.getCardId());
            if(card.isPresent()){
                String cardNumber = card.get().getMaskedNumber();
                transactionDTO.setCardNumber(cardNumber);
            }

            list.add(transactionDTO);
        }


        TransactionListDTO listDTO = new TransactionListDTO();
        listDTO.setTransactionList(list);



        return ResponseEntity.ok(listDTO);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<?> getTransaction(@PathVariable String id, @RequestHeader("Authorization") String jwtToken) {
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));


        if(transactionRepository.findByUserIdAndId(userIdFromToken, id).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Transaction not found");
        }
        Transaction transaction = transactionRepository.findByUserIdAndId(userIdFromToken, id).get();

        TransactionDTO transactionDTO = new TransactionDTO();
        transactionDTO.setId(transaction.getId());
        transactionDTO.setStatus(transaction.getStatus());
        transactionDTO.setAmount(transaction.getAmount());
        transactionDTO.setCardId(transaction.getCardId());
        transactionDTO.setCreatedAt(transaction.getCreatedAt());
        transactionDTO.setUpdatedAt(transaction.getUpdatedAt());
        transactionDTO.setPurpose(transaction.getPurpose());

        return ResponseEntity.ok(transactionDTO);
    }



    @GetMapping("/getAdminTransaction")
    public ResponseEntity<?> getAllAdminProfitTransaction( @RequestHeader("Authorization") String jwtToken) {
        System.out.println("è arrivata la richiesta di transaction/get");
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));


        List<Transaction> transactions = transactionRepository.findByUserIdAndPurpose( userIdFromToken,  PaymentPurpose.ADMIN_PROFIT);
        System.out.println(transactions);
        if(transactions.isEmpty()){

            TransactionListDTO transactionListDTO = new TransactionListDTO();
            System.out.println("transactions vuota");

            //la chiamata comunque funziona, semplicemente non sono state fatte transazioni
            transactionListDTO.setTransactionList(new ArrayList<>());
            return ResponseEntity.ok(transactionListDTO);
        }

        List<TransactionDTO> list = new ArrayList<TransactionDTO>();

        for(Transaction tr: transactions){
            TransactionDTO transactionDTO = new TransactionDTO();
            transactionDTO.setId(tr.getId());
            transactionDTO.setStatus(tr.getStatus());
            transactionDTO.setAmount(tr.getAmount());
            transactionDTO.setCardId(tr.getCardId());
            transactionDTO.setCreatedAt(tr.getCreatedAt());
            transactionDTO.setUpdatedAt(tr.getUpdatedAt());
            transactionDTO.setPurpose(tr.getPurpose());



            list.add(transactionDTO);
        }


        TransactionListDTO listDTO = new TransactionListDTO();
        listDTO.setTransactionList(list);



        return ResponseEntity.ok(listDTO);
    }

    @PostMapping("/addFunds")
    public ResponseEntity<?> addFunds(@RequestBody TransactionDTO transactionDTO, @RequestHeader("Authorization") String jwtToken){
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        if(cardRepository.findByUserId(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User has no cards");
        }
        if(cardRepository.findById(transactionDTO.getCardId()).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found");
        }
        if(!cardRepository.findById(transactionDTO.getCardId()).get().getUserId().equals(userIdFromToken)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not authorized for this card");
        }

        Transaction transaction = new Transaction();

        //logica per aggiungere transazione nel database e preparare il DTO con cui rispondere
        transaction.setUserId(userIdFromToken);
        transaction.setCardId(transactionDTO.getCardId());
        transaction.setAmount(transactionDTO.getAmount());
        Date now = new Date();
        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);
        transaction.setStatus(TransactionStatus.PENDING);
        transactionDTO.setStatus(TransactionStatus.PENDING);

        transaction.setPurpose(PaymentPurpose.PAYMENT);
        transactionDTO.setPurpose(PaymentPurpose.PAYMENT);

        transaction = transactionRepository.save(transaction);
        transactionDTO.setId(transaction.getId());




        //creo transazione per l'admin, per poi recuperare i guadagni





        //logica per mandare l'evento a rabbit, con coda semplice
        PaymentMessageDTO paymentMessageDTO = new PaymentMessageDTO();
        paymentMessageDTO.setUserId(userIdFromToken);
        paymentMessageDTO.setTransactionId(transaction.getId());
        paymentMessageDTO.setAmount(transaction.getAmount());

        paymentMessageDTO.setPaymentPurpose(PaymentPurpose.PAYMENT);

        double adminPercentage=0.2;// di default
        Optional<PaymentConfiguration> paymentConfiguration = paymentConfigurationRepository.findById("paymentConfiguration");
        if(paymentConfiguration.isPresent()){
            adminPercentage=paymentConfiguration.get().getAdminPercentage();
        }

        paymentMessageDTO.setAdminPercentage(adminPercentage);
        rabbitTemplate.convertAndSend(RabbitConfig.PAYMENT_COMMAND_QUEUE_NAME, paymentMessageDTO);

        return ResponseEntity.ok(transactionDTO);
    }


    @PostMapping("/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody TransactionDTO transactionDTO, @RequestHeader("Authorization") String jwtToken){
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        if(cardRepository.findByUserId(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User has no cards"); //404
        }
        if(cardRepository.findById(transactionDTO.getCardId()).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found");  //404
        }
        if(!cardRepository.findById(transactionDTO.getCardId()).get().getUserId().equals(userIdFromToken)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not authorized for this card");  //403
        }

        Transaction transaction = new Transaction();

        //logica per aggiungere transazione nel database e preparare il DTO con cui rispondere
        transaction.setUserId(userIdFromToken);
        transaction.setCardId(transactionDTO.getCardId());
        transaction.setAmount(transactionDTO.getAmount());
        Date now = new Date();
        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);
        transaction.setStatus(TransactionStatus.PENDING);
        transactionDTO.setStatus(TransactionStatus.PENDING);
        transaction.setPurpose(PaymentPurpose.WITHDRAW);


        transactionDTO.setPurpose(PaymentPurpose.WITHDRAW);


        transaction = transactionRepository.save(transaction);
        transactionDTO.setId(transaction.getId());


        //logica per mandare l'evento a rabbit, con coda semplice
        PaymentMessageDTO paymentMessageDTO = new PaymentMessageDTO();
        paymentMessageDTO.setUserId(userIdFromToken);
        paymentMessageDTO.setTransactionId(transaction.getId());
        paymentMessageDTO.setAmount(transaction.getAmount());

        paymentMessageDTO.setPaymentPurpose(PaymentPurpose.WITHDRAW);


        //qui non serve la percentage dell'admin


        rabbitTemplate.convertAndSend(RabbitConfig.PAYMENT_COMMAND_QUEUE_NAME, paymentMessageDTO);


        return ResponseEntity.ok(transactionDTO);
    }

}