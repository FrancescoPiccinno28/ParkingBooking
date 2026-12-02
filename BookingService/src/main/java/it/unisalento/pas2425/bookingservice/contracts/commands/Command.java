package it.unisalento.pas2425.bookingservice.contracts.commands;

public interface Command {
    String message = "";
    String sagaId = "";
    String getSagaId();
    String getMessage();
    void setMessage(String message);
    void setSagaId(String sagaId);
}
