package it.unisalento.pas2425.bookingservice.dto.sagaDto;

import java.util.List;

public class SagaListDTO {

    private List<SagaStateDTO> sagaStateList;

    public List<SagaStateDTO> getSagaStateList() {
        return sagaStateList;
    }

    public void setSagaStateList(List<SagaStateDTO> sagaStateList) {
        this.sagaStateList = sagaStateList;


    }
}
