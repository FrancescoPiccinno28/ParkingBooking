package it.unisalento.pas2425.paymentservice.dto;

import java.util.List;

public class CardListDTO {
    private List<CardDTO> cardList;

    public List<CardDTO> getCardList() {
        return cardList;
    }

    public void setCardList(List<CardDTO> cards) {
        this.cardList = cards;
    }
}
