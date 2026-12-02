package it.unisalento.pas2425.paymentservice.restcontrollers;

import it.unisalento.pas2425.paymentservice.domain.Card;
import it.unisalento.pas2425.paymentservice.domain.Transaction;
import it.unisalento.pas2425.paymentservice.dto.CardDTO;
import it.unisalento.pas2425.paymentservice.dto.CardListDTO;
import it.unisalento.pas2425.paymentservice.dto.TransactionDTO;
import it.unisalento.pas2425.paymentservice.dto.TransactionListDTO;
import it.unisalento.pas2425.paymentservice.repositories.CardRepository;
import it.unisalento.pas2425.paymentservice.repositories.TransactionRepository;
import it.unisalento.pas2425.paymentservice.security.JwtUtilities;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.apache.commons.codec.digest.DigestUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payment/card")
public class CardRestController {

    @Autowired
    private JwtUtilities jwtUtilities;


    @Autowired
    private CardRepository cardRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;


    @GetMapping("/get/{id}")
    public ResponseEntity<?> getCard(@PathVariable String id, @RequestHeader("Authorization") String jwtToken) {

        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));



        if(cardRepository.findById(id).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found");
        }else if(!cardRepository.findById(id).get().getUserId().equals(userIdFromToken)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not authorized for this card");
        }

        Card card = cardRepository.findById(id).get();

        CardDTO cardDTO = new CardDTO();
        cardDTO.setUserId(card.getUserId());
        cardDTO.setMaskedNumber(card.getMaskedNumber());
        cardDTO.setCardType(card.getCardType());
        cardDTO.setExpiryDate(card.getExpiryDate());
        //cardDTO.setHashedPin(card.getHashedPin());
        cardDTO.setCvv(card.getCvv());
        cardDTO.setId(card.getId());


        return ResponseEntity.ok(cardDTO);

    }


    @GetMapping("/get")
    public ResponseEntity<?> getAll( @RequestHeader("Authorization") String jwtToken) {
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));


        List<Card> cards = cardRepository.findByUserId(userIdFromToken);
//        if(cards.isEmpty()){
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User has no cards");
//        }
        //se non ci sono carte, mando indietro un dto vuoto

        List<CardDTO> list = new ArrayList<CardDTO>();

        for(Card c: cards){
            CardDTO cardDTO = new CardDTO();
            cardDTO.setId(c.getId());
            cardDTO.setMaskedNumber(c.getMaskedNumber());
            cardDTO.setCardType(c.getCardType());
            cardDTO.setExpiryDate(c.getExpiryDate());
            cardDTO.setUserId(c.getUserId());
            //cardDTO.setHashedPin(null);
            cardDTO.setCvv(null);
            cardDTO.setPreferred(c.isPreferred());

            list.add(cardDTO);
        }
        System.out.println("stampo carte");


        CardListDTO listDTO = new CardListDTO();
        listDTO.setCardList(list);



        return ResponseEntity.ok(listDTO);
    }


    @PostMapping("/add")
    public ResponseEntity<?> addCard(@RequestHeader("Authorization") String jwtToken,@RequestBody CardDTO cardDTO){
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));

        Card card = new Card();
        card.setUserId(userIdFromToken);
        card.setMaskedNumber(cardDTO.getMaskedNumber());
        card.setCardType(cardDTO.getCardType());
        card.setExpiryDate(cardDTO.getExpiryDate());
        //card.setHashedPin(cardDTO.getHashedPin());
        card.setCvv(cardDTO.getCvv());

        String raw = card.getUserId() + card.getCardType() + card.getExpiryDate() +
                card.getMaskedNumber()+
                card.getCvv(); //+ card.getHashedPin();
        String cardIdentifier = DigestUtils.sha256Hex(raw);


        if(cardRepository.findByCardIdentifier(cardIdentifier).isPresent()){
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Card already in the database");
        }
        System.out.println("adding card");
        card.setCardIdentifier(cardIdentifier);
        card = cardRepository.save(card);  //gioco per generare l'id
        cardDTO.setId(card.getId());


        return ResponseEntity.ok(cardDTO);
    }

    @DeleteMapping("/remove/{id}")
    public ResponseEntity<?> removeCard(@PathVariable String id, @RequestHeader("Authorization") String jwtToken) {
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));

        if(cardRepository.findByUserId(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User has no cards");
        }if(cardRepository.findById(id).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found");
        }
        Card card = cardRepository.findById(id).get();
        if(!card.getUserId().equals(userIdFromToken)){
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not authorized for this card");
        }
        cardRepository.deleteById(id);
        return ResponseEntity.ok("Card has been successfully removed");
    }


    @PatchMapping("/setPreferred/{id}")
    public ResponseEntity<?> setPreferred(@RequestHeader("Authorization") String jwtToken, @PathVariable String id) {


        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));


        if(cardRepository.findByUserId(userIdFromToken).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User has no cards");
        }if(cardRepository.findById(id).isEmpty()){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Card not found");
        }

        Card card = cardRepository.findById(id).get();

        // Verifica appartenenza all'utente
        if (!userIdFromToken.equals(card.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User not authorized for this card");
        }

        // Disattiva tutte le altre carte dell'utente
        List<Card> otherCards = cardRepository.findByUserIdAndIdNot(
                userIdFromToken, id);
        otherCards.stream()
                .filter(Card::isPreferred)
                .forEach(c -> c.setPreferred(false));
        cardRepository.saveAll(otherCards);

        // Imposta preferred sulla carta selezionata
        card.setPreferred(true);
        cardRepository.save(card);


        return ResponseEntity.ok("Preferred card successfully updated");
    }


    @GetMapping("/getPreferred")
    public ResponseEntity<?> getPreferredCard(@RequestHeader("Authorization") String jwtToken) {
        String jwt = jwtToken.startsWith("Bearer ") ? jwtToken.substring(7) : jwtToken;
        String userIdFromToken;
        try {
            userIdFromToken = jwtUtilities.extractClaim(jwt, claims -> claims.get("userId", String.class));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        }

        Optional<Card> preferredCardOpt = cardRepository.findByUserIdAndIsPreferredTrue(userIdFromToken);

        if (preferredCardOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No preferred card found");
        }

        Card card = preferredCardOpt.get();

        // TODO: Mappa Card in CardDTO (se usi una classe diversa per l'esposizione)
        CardDTO dto = new CardDTO();
        dto.setId(card.getId());
        dto.setMaskedNumber(card.getMaskedNumber());
        dto.setExpiryDate(card.getExpiryDate());
        dto.setCardType(card.getCardType());
        dto.setPreferred(card.isPreferred());


        return ResponseEntity.ok(dto);
    }
}