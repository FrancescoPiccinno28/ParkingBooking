package it.unisalento.pas2425.walletservice.contracts.sagacontracts.rollback;

public interface RollBackCommand {
    String message = "";
    String sagaId = "";
    String getSagaId();
    String getMessage();
    void setMessage(String message);
    void setSagaId(String sagaId);
    int type = 0; //motivo del rollback
}
