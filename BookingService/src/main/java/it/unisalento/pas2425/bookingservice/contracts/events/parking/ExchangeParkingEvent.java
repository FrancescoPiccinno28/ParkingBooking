package it.unisalento.pas2425.bookingservice.contracts.events.parking;

import it.unisalento.pas2425.bookingservice.contracts.events.Event;

public class ExchangeParkingEvent implements Event {

    private String parkingId;

    private String sagaId;

    private int statusCode;

    private String message;


    public String getParkingId() {
        return parkingId;
    }

    public void setParkingId(String parkingId) {
        this.parkingId = parkingId;
    }

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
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
