package it.unisalento.pas2425.walletservice.contracts.paymentcontracts;

import it.unisalento.pas2425.walletservice.domain.paymentdomain.PaymentPurpose;

public class PaymentMessageDTO {

    private String userId;
    private String transactionId;
    private double amount;
    private PaymentPurpose paymentPurpose;
    private double adminPercentage; //valore da 0 ad 1

    public double getAdminPercentage() {
        return adminPercentage;
    }

    public void setAdminPercentage(double adminPercentage) {
        this.adminPercentage = adminPercentage;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentPurpose getPaymentPurpose() {
        return paymentPurpose;
    }

    public void setPaymentPurpose(PaymentPurpose paymentPurpose) {
        this.paymentPurpose = paymentPurpose;
    }
}
