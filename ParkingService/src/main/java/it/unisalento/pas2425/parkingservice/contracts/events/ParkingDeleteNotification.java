package it.unisalento.pas2425.parkingservice.contracts.events;

import java.util.List;

public class ParkingDeleteNotification {
    private List<String> sagaIds;

    public List<String> getSagaIds() {
        return sagaIds;
    }

    public void setSagaIds(List<String> sagaIds) {
        this.sagaIds = sagaIds;
    }
}
