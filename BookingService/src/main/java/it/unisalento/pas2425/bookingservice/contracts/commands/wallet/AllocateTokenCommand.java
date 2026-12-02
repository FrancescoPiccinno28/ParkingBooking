package it.unisalento.pas2425.bookingservice.contracts.commands.wallet;

import it.unisalento.pas2425.bookingservice.contracts.commands.Command;

public class AllocateTokenCommand  implements Command {

    private String buyerId;

    private double amount;

    private String sagaId;

    private String message;

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public void setMessage(String message) {
        this.message = message;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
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



    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }
}
