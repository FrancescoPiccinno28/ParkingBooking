package it.unisalento.pas2425.parkingservice.dto;

import java.util.List;

public class ParkingListDTO {

    private List<ParkingDTO> parkingsList;

    public List<ParkingDTO> getParkingsList() {
        return parkingsList;
    }

    public void setParkingsList(List<ParkingDTO> parkingsList) {
        this.parkingsList = parkingsList;
    }
}
