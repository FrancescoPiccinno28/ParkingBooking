package it.unisalento.pas2425.walletservice.contracts.sagacontracts.events;

public interface Event {
     String message = "";
     String sagaId = "";
     String getSagaId();
     String getMessage();
     void setMessage(String message);
     void setSagaId(String sagaId);
}
