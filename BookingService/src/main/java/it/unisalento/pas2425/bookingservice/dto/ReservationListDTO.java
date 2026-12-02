package it.unisalento.pas2425.bookingservice.dto;

import java.util.List;

public class ReservationListDTO {
    private List<ReservationDTO> reservations;

    public List<ReservationDTO> getReservations() {
        return reservations;
    }

    public void setReservations(List<ReservationDTO> reservations) {
        this.reservations = reservations;
    }
}
