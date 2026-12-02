package it.unisalento.pas2425.paymentservice.dto;

import java.util.List;

public class TransactionListDTO {
    private List<TransactionDTO> transactionList;

    public List<TransactionDTO> getTransactionList() {
        return transactionList;
    }

    public void setTransactionList(List<TransactionDTO> transactionList) {
        this.transactionList = transactionList;
    }
}
