package it.unisalento.pas2425.bookingservice.contracts.commands.parking;

import it.unisalento.pas2425.bookingservice.contracts.commands.Command;

public class ExchangeParkingCommand implements Command {

    private String parkingId;

    private String sagaId;

    private String buyerId;

    private String message;

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public void setMessage(String message) {
        this.message = message;
    }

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

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }
}
