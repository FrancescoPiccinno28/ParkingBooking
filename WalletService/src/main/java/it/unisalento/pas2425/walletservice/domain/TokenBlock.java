package it.unisalento.pas2425.walletservice.domain;

import java.time.Instant;

//classe che rappresenta i token in freeze a causa di processi saga
public class TokenBlock {
    String sagaId;
    double amount;
    Instant createdAt;

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
