package it.unisalento.pas2425.walletservice.contracts.paymentcontracts;

import it.unisalento.pas2425.walletservice.domain.paymentdomain.PaymentPurpose;

public class PaymentEventDTO {

    private String transactionId;
    private int statusCode;
    private String message;
    private PaymentPurpose purpose;
    private double adminAmount;
    private String adminId;

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public double getAdminAmount() {
        return adminAmount;
    }

    public void setAdminAmount(double adminAmount) {
        this.adminAmount = adminAmount;
    }

    public PaymentPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(PaymentPurpose purpose) {
        this.purpose = purpose;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
