package it.unisalento.pas2425.walletservice.service;

import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.AllocateTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands.ExchangeTokenCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.ExchangeTokenEvent;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.TokenAllocationEvent;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.ResetCommandWallet;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.RollBackCommand;
import it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback.TokenAllocationRollBackCommand;
import it.unisalento.pas2425.walletservice.domain.TokenBlock;
import it.unisalento.pas2425.walletservice.domain.Transaction;
import it.unisalento.pas2425.walletservice.domain.Wallet;
import it.unisalento.pas2425.walletservice.repositories.TransactionRepository;
import it.unisalento.pas2425.walletservice.repositories.WalletRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class WalletSagaService {


   @Autowired
    private WalletRepository walletRepository;

    @Autowired
    @Qualifier("sagaRabbitTemplate")
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private TransactionRepository transactionRepository;

    //l'autenticazione dell'utente viene gestita al di fuori
//    public void addFunds(String userId, Optional<Double> amount) {
//        if (amount.isEmpty() || amount.get() <= 0) {
//            throw new IllegalArgumentException("L'importo da aggiungere deve essere positivo.");
//        }
//
//        double amountDouble = amount.get();
//
//        Optional<Wallet> optionalWallet = walletRepository.findByIdUser(userId);
//        if (optionalWallet.isEmpty()) {
//            throw new IllegalArgumentException("Wallet non trovato per l'utente: " + userId);
//        }
//
//        Wallet wallet = optionalWallet.get();
//        wallet.setToken(wallet.getToken() + amountDouble);
//        walletRepository.save(wallet);
//    }
//
//    public void removeFunds(String userId, Optional<Double> amount) {
//        if (amount.isEmpty() || amount.get() <= 0) {
//            throw new IllegalArgumentException("L'importo da rimuovere deve essere positivo.");
//        }
//
//        double amountDouble = amount.get();
//
//        Optional<Wallet> optionalWallet = walletRepository.findByIdUser(userId);
//        if (optionalWallet.isEmpty()) {
//            throw new IllegalArgumentException("Wallet non trovato per l'utente: " + userId);
//        }
//
//        Wallet wallet = optionalWallet.get();
//        wallet.setToken(wallet.getToken() - amountDouble);
//        walletRepository.save(wallet);
//    }
//
//    public void manageFunds(Optional<String> idBuyer,Optional<String> idVendor, Optional<Double> amount){
//        if(idBuyer.isEmpty() || idVendor.isEmpty() || amount.isEmpty() || amount.get() <= 0){
//            throw new IllegalArgumentException("Le specifiche del pagamento sono errate");
//        }
//        Optional<Wallet> optionalWalletBuyer = walletRepository.findByIdUser(idBuyer.get());
//        Optional<Wallet> optionalWalletVendor = walletRepository.findByIdUser(idVendor.get());
//        if(optionalWalletBuyer.isEmpty() || optionalWalletVendor.isEmpty()){
//            throw new IllegalArgumentException("Wallet non trovato per l'utente: " + idBuyer.get() + " o " + idVendor.get());
//        }
//
//        if(optionalWalletBuyer.get().getToken() < amount.get()){
//            throw new IllegalArgumentException("Il saldo non è sufficiente per effettuare il pagamento");
//        }
//
//        Wallet walletBuyer = optionalWalletBuyer.get();
//        Wallet walletVendor = optionalWalletVendor.get();
//
//        walletBuyer.setToken(walletBuyer.getToken() - amount.get());
//        walletVendor.setToken(walletVendor.getToken() + amount.get());
//
//        walletRepository.save(walletBuyer);
//        walletRepository.save(walletVendor);
//
//    }
//


//    public void allocateToken(AllocateTokenCommand command){
//        System.out.println("sei dentro allocateToken in walletService");
//
//        Optional<Wallet> optionalWallet  = walletRepository.findByIdUser(command.getBuyerId());
//        if(optionalWallet.isEmpty()){
//            throw new IllegalArgumentException("Wallet non trovato per l'utente: " + command.getBuyerId());
//        }
//
//        //giusto per migliorare la leggibilità delle prossime righe
//        Wallet wallet=optionalWallet.get();
//
//        double amount=command.getAmount();
//        try{
//            if(wallet.getToken()>=amount){
//                List<TokenBlock> blockedTokens = wallet.getBlockedTokens();
//                TokenBlock tokenBlock = new TokenBlock();
//                tokenBlock.setAmount(amount);
//                tokenBlock.setCreatedAt(Instant.now());
//                tokenBlock.setSagaId(command.getSagaId());
//                blockedTokens.add(tokenBlock);
//
//
//                wallet.setBlockedTokens(blockedTokens);
//
//
//                wallet.setToken(wallet.getToken()-amount);
//                walletRepository.save(wallet);
//
//                TokenAllocatedEvent event = new TokenAllocatedEvent();
//                event.setSagaId(command.getSagaId());
//                event.setBuyerId(command.getBuyerId());
//                event.setTimestamp(Instant.now());
//                rabbitTemplate.convertAndSend("saga-topic-exchange", "events.wallet.allocated_token",event);
//            }else{
//                throw new Exception("Fondi insufficienti per effettuare la prenotazione");
//            }
//        }catch(Exception e){
//            TokenAllocationFailedEvent event = new TokenAllocationFailedEvent();
//            event.setSagaId(command.getSagaId());
//            event.setTimestamp(Instant.now());
//            event.setFailureReason(e.getMessage());
//            rabbitTemplate.convertAndSend("saga-topic-exchange", "events.wallet.failed_token_allocation",event);
//        }
//    }


    public void rollBack(RollBackCommand command){

        if(command instanceof TokenAllocationRollBackCommand){
            rollBackTokenAllocation((TokenAllocationRollBackCommand) command);
        }else if( command instanceof ResetCommandWallet){
            rollBackReset((ResetCommandWallet) command);
        }



    }

    public void rollBackTokenAllocation(TokenAllocationRollBackCommand command) {
        Wallet wallet = null;

        // 1. Se buyerId è presente, usa quello
        if (command.getBuyerId() != null && !command.getBuyerId().isBlank()) {
            wallet = walletRepository.findByIdUser(command.getBuyerId())
                    .orElseThrow(() -> new NoSuchElementException("Wallet non trovato per l'utente: " + command.getBuyerId()));
        } else {
            // 2. Altrimenti cerca il wallet che contiene il sagaId
            List<Wallet> allWallets = walletRepository.findAll();
            for (Wallet w : allWallets) {
                if (w.getBlockedTokens() != null) {
                    boolean match = w.getBlockedTokens().stream()
                            .anyMatch(tb -> tb.getSagaId().equals(command.getSagaId()));
                    if (match) {
                        wallet = w;
                        break;
                    }
                }
            }

            if (wallet == null) {
                throw new NoSuchElementException("Nessun wallet contiene il sagaId: " + command.getSagaId());
            }
        }

        // 3. Ripristina i token e rimuovi il blocco
        wallet.setToken(wallet.getToken() + command.getAmount());

        List<TokenBlock> updatedBlocks = wallet.getBlockedTokens().stream()
                .filter(tb -> !tb.getSagaId().equals(command.getSagaId()))
                .toList();

        wallet.setBlockedTokens(updatedBlocks);
        walletRepository.save(wallet);

        System.out.println("rollBack terminato");
    }

//    public void rollBackTokenExchange(TokenExchangeRollBackCommand command){
//
//
//
//    }

    public void rollBackReset(ResetCommandWallet command){

        String sagaId = command.getSagaId();

        Wallet wallet=walletRepository.findByIdUser(command.getBuyerId()).
                orElseThrow(() -> new RuntimeException("Wallet not found"));

        Optional<TokenBlock> match = wallet.getBlockedTokens().stream()
                .filter(bt -> bt.getSagaId().equals(sagaId))
                .findFirst();

        if (match.isEmpty()) {
            throw new RuntimeException("Blocked token with sagaId " + sagaId + " not found");
        }

        double amountToRefund = match.get().getAmount();

        wallet.getBlockedTokens().removeIf(bt -> bt.getSagaId().equals(sagaId));

        wallet.setToken(wallet.getToken() + amountToRefund);
        walletRepository.save(wallet);

    }

    public void allocateToken(AllocateTokenCommand command){
        System.out.println("sei dentro allocateToken in walletService");

        Optional<Wallet> optionalWallet  = walletRepository.findByIdUser(command.getBuyerId());
        if(optionalWallet.isEmpty()){
            throw new IllegalArgumentException("Wallet non trovato per l'utente: " + command.getBuyerId());
        }

        //giusto per migliorare la leggibilità delle prossime righe
        Wallet wallet=optionalWallet.get();

        double amount=command.getAmount();
        try{
            if(wallet.getToken()>=amount){
                List<TokenBlock> blockedTokens = wallet.getBlockedTokens();
                System.out.println("blocked Tokens:"+blockedTokens);
                TokenBlock tokenBlock = new TokenBlock();
                tokenBlock.setAmount(amount);
                tokenBlock.setCreatedAt(Instant.now());
                tokenBlock.setSagaId(command.getSagaId());
                System.out.println("tokenBlock:"+tokenBlock);
                blockedTokens.add(tokenBlock);
                System.out.println("blocked Tokens2:"+blockedTokens);


                wallet.setBlockedTokens(blockedTokens);


                wallet.setToken(wallet.getToken()-amount);
                walletRepository.save(wallet);

                TokenAllocationEvent event = new TokenAllocationEvent();
                event.setSagaId(command.getSagaId());
                event.setBuyerId(command.getBuyerId());
                event.setTimestamp(Instant.now());
                event.setStatusCode(0);
                event.setMessage("success");
                System.out.println("inviato successo");
                rabbitTemplate.convertAndSend("saga-topic-exchange", "events.wallet.allocated_token",event);
            }else{
                throw new Exception("Fondi insufficienti per effettuare la prenotazione");
            }
        }catch(Exception e){
            TokenAllocationEvent event = new TokenAllocationEvent();
            event.setSagaId(command.getSagaId());
            event.setTimestamp(Instant.now());
            event.setStatusCode(1);
            event.setMessage(e.getMessage());

            System.out.println("inviato errore" + e.getMessage());
            System.out.println("inviato fallimento");
            rabbitTemplate.convertAndSend("saga-topic-exchange", "events.wallet.failed_token_allocation",event);
        }
    }

    public void exchangeToken(ExchangeTokenCommand command){
        Optional<Wallet> optionalBuyerWallet  = walletRepository.findByIdUser(command.getBuyerId());
        Optional<Wallet> optionalSellerWallet  = walletRepository.findByIdUser(command.getSellerId());


        ExchangeTokenEvent event = new ExchangeTokenEvent();
        event.setSagaId(command.getSagaId());

        Optional<Double> amountOpt = optionalBuyerWallet.get().getBlockedTokens().stream()
                .filter(block -> command.getSagaId().equals(block.getSagaId()))
                .map(TokenBlock::getAmount).findFirst();

         if(optionalBuyerWallet.isEmpty() || optionalSellerWallet.isEmpty()){

             event.setStatusCode(1);
             event.setMessage("Wallet non disponibili nel database");

         }
         //non serve perchè qui io ho già bloccato i token necessari
//         else if(optionalBuyerWallet.get().getToken()<command.getAmount()){
//
//             event.setStatusCode(1);
//             event.setMessage("Fondi insufficienti per effettuare la prenotazione");
//
//         }
         else if(amountOpt.isEmpty() || amountOpt.get()< command.getAmount()) {

                 event.setStatusCode(1);
                 event.setMessage("Anomaly: discrepancy between request and buyer wallet blocked token for the specified request");
         }else{

             Wallet buyerWallet = optionalBuyerWallet.get();
             Wallet sellerWallet = optionalSellerWallet.get();

             //rimuove dagli attempt
             buyerWallet.getBlockedTokens().removeIf(block -> command.getSagaId().equals(block.getSagaId()));
             sellerWallet.setToken(sellerWallet.getToken()+amountOpt.get());

             walletRepository.save(buyerWallet);
             walletRepository.save(sellerWallet);


             Transaction transaction = new Transaction();
             transaction.setAmount(amountOpt.get());
             transaction.setBuyerId(command.getBuyerId());
             transaction.setSellerId(command.getSellerId());
             transaction.setDate(new Date());
             transaction.setParkingId(command.getParkingId()); // serve per gestire report sui luoghi
             transactionRepository.save(transaction);

             event.setStatusCode(0);
             event.setMessage("Token successfully swapped");
             event.setTokenUsed(amountOpt.get());
             event.setTransactionId(transaction.getTransactionId());

         }
//         if(event.getStatusCode()==1){
//             //fallimento, si fa rollback, il comando viene creato e passato internamente, per mantentere un'unica
//             //interfaccia di funzione di rollback, nel caso di volerla scalabile
//
//             TokenExchangeRollBackCommand cmd = new TokenExchangeRollBackCommand();
//             cmd.setBuyerId(command.getBuyerId());
//             cmd.setMessage("Exchange Token failed");
//             cmd.setSagaId(command.getSagaId());
//
//             rollBack(cmd);
//         }
        rabbitTemplate.convertAndSend("saga-topic-exchange", "events.wallet.tokenExchange",event);

    }


}
