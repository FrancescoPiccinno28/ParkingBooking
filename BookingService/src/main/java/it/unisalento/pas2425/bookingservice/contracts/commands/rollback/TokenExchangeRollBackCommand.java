package it.unisalento.pas2425.bookingservice.contracts.commands.rollback;

import it.unisalento.pas2425.bookingservice.contracts.commands.RollBackCommand;

public class TokenExchangeRollBackCommand implements RollBackCommand {
    private String sagaId;

    private String buyerId;

    private String message;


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


    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }


}
