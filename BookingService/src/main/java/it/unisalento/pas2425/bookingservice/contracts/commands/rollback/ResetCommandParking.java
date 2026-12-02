package it.unisalento.pas2425.bookingservice.contracts.commands.rollback;


import it.unisalento.pas2425.bookingservice.contracts.commands.RollBackCommand;

import java.util.Date;

public class ResetCommandParking implements RollBackCommand {
    private String sagaId;

    private String message;

    private String sellerId;

    private String parkingId;

    private Date originalStartTime;

    public Date getOriginalStartTime() {
        return originalStartTime;
    }

    public void setOriginalStartTime(Date originalStartTime) {
        this.originalStartTime = originalStartTime;
    }

    public String getParkingId() {
        return parkingId;
    }
    public void setParkingId(String parkingId) {
        this.parkingId = parkingId;
    }

    @Override
    public String getSagaId() {
        return sagaId;
    }

    @Override
    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public void setMessage(String message) {
        this.message = message;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

}
