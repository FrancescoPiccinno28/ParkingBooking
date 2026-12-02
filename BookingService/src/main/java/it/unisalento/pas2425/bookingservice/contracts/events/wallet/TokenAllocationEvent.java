package it.unisalento.pas2425.bookingservice.contracts.events.wallet;

import it.unisalento.pas2425.bookingservice.contracts.events.Event;

import java.time.Instant;

public class TokenAllocationEvent implements Event {

    private String sagaId;

    private String buyerId;

    private Instant timestamp;

    private int statusCode;  //0 success, 1 failed

    private String message;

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

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
