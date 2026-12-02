package it.unisalento.pas2425.parkingservice.dto;

import java.util.List;

public class ParkingQueryDTO {
    private List<String> requestedParkingsIds;

    public List<String> getRequestedParkingsIds() {
        return requestedParkingsIds;
    }

    public void setRequestedParkingsIds(List<String> requestedParkingsIds) {
        this.requestedParkingsIds = requestedParkingsIds;
    }
}
