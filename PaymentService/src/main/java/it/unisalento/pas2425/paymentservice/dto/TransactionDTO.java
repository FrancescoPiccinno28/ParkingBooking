package it.unisalento.pas2425.paymentservice.dto;

import it.unisalento.pas2425.paymentservice.domain.PaymentPurpose;
import it.unisalento.pas2425.paymentservice.domain.TransactionStatus;

import java.util.Date;

public class TransactionDTO {


    private String id;
    //private String userId;  //user Id prelevato dal jwt
    private String cardId;
    //private String walletId;  //userId e walletId sono univoci per un wallet

    private double amount;
    private PaymentPurpose purpose;

    public PaymentPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(PaymentPurpose purpose) {
        this.purpose = purpose;
    }

    private TransactionStatus status;
    private Date createdAt;
    private Date updatedAt;
    private String cardNumber;

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    //    public String getUserId() {
//        return userId;
//    }
//
//    public void setUserId(String userId) {
//        this.userId = userId;
//    }

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

//    public String getWalletId() {
//        return walletId;
//    }
//
//    public void setWalletId(String walletId) {
//        this.walletId = walletId;
//    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
