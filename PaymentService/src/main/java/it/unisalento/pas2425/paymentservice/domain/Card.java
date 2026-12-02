package it.unisalento.pas2425.paymentservice.domain;

import org.springframework.data.annotation.Id;

import java.security.SecureRandom;

public class Card {
    @Id
    private String id;

    private String userId;             // A chi appartiene la carta
    private String maskedNumber;       // Es. **** **** **** 1234
    private String cardType;           // VISA, MASTERCARD, ecc.
    private String expiryDate;         // Formato: MM/YY
//    private String hashedPin;          // Hash del PIN (es. BCrypt)
    private String cardIdentifier;     //uso per distinguere due carte, contiene informazioni, non passabile con dto
    private boolean isPreferred;         // Se è la carta predefinita
    private String cvv;

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMaskedNumber() {
        return maskedNumber;
    }

    public void setMaskedNumber(String maskedNumber) {
        this.maskedNumber = maskedNumber;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

//    public String getHashedPin() {
//        return hashedPin;
//    }
//
//    public void setHashedPin(String hashedPin) {
//        this.hashedPin = hashedPin;
//    }


    public boolean isPreferred() {
        return isPreferred;
    }

    public void setPreferred(boolean preferred) {
        isPreferred = preferred;
    }

    public String getCardIdentifier() {
        return cardIdentifier;
    }

    public void setCardIdentifier(String cardIdentifier) {
        this.cardIdentifier = cardIdentifier;
    }
}
