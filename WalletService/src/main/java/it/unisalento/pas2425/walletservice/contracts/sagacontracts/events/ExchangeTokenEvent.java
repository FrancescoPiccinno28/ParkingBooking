package it.unisalento.pas2425.walletservice.contracts.sagacontracts.events;

import it.unisalento.pas2425.walletservice.contracts.sagacontracts.events.Event;

public class ExchangeTokenEvent implements Event {

    private String sagaId;

    private String message;

    private int statusCode;

    private String transactionId;

    private Double tokenUsed;

    public Double getTokenUsed() {
        return tokenUsed;
    }

    public void setTokenUsed(Double tokenUsed) {
        this.tokenUsed = tokenUsed;
    }

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
}
