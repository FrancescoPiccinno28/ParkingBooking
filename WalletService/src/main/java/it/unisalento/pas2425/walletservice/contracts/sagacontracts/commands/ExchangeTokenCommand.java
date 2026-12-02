package it.unisalento.pas2425.walletservice.contracts.sagacontracts.commands;

public class ExchangeTokenCommand implements Command {
    private String buyerId;
    private String sellerId;
    private double amount;
    private String sagaId;
    private String message;

    private String parkingId;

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

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getSagaId() {
        return sagaId;
    }


    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public void setMessage(String message) {
        this.message = message;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }
}
