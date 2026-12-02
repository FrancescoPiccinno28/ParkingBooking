package it.unisalento.pas2425.bookingservice.contracts.commands.rollback;

import it.unisalento.pas2425.bookingservice.contracts.commands.RollBackCommand;

public class RollBackBlockParkingCommand  implements RollBackCommand {
    private String sagaId;
    private String message;
    private String parkingId;
    private String buyerId;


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

    public String getParkingId() {
        return parkingId;
    }

    public void setParkingId(String parkingId) {
        this.parkingId = parkingId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }
}
