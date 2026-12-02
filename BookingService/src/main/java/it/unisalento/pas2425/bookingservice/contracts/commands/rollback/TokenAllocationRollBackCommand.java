package it.unisalento.pas2425.bookingservice.contracts.commands.rollback;

import it.unisalento.pas2425.bookingservice.contracts.commands.RollBackCommand;

public class TokenAllocationRollBackCommand  implements RollBackCommand {

    private String sagaId;
    private String message;

    private String buyerId;
    private double amount;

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
}
