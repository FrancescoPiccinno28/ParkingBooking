package it.unisalento.pas2425.parkingservice.dto;

import it.unisalento.pas2425.parkingservice.domain.Parking;
import it.unisalento.pas2425.parkingservice.domain.ParkingStatus;
import it.unisalento.pas2425.parkingservice.domain.ReservationAttempt;
import org.springframework.data.annotation.Id;

import java.util.Date;
import java.util.List;

public class ParkingDTO {


    private String id;

    private String indirizzo;

    private String providerUserId;

    private double latitude;

    private double longitude;

    private Date startTime;

    private Date expirationTime;

    private Parking.VeichleType vehicleType;

    private double tokenRequested;

    private String details;

    private ParkingStatus status = ParkingStatus.AVAILABLE;

    private List<ReservationAttempt>  reservationAttemptList;

    public List<ReservationAttempt> getReservationAttemptList() {
        return reservationAttemptList;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    public void setReservationAttemptList(List<ReservationAttempt> reservationAttemptList) {
        this.reservationAttemptList = reservationAttemptList;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public void setProviderUserId(String providerUserId) {
        this.providerUserId = providerUserId;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Parking.VeichleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Parking.VeichleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public double getTokenRequested() {
        return tokenRequested;
    }

    public void setTokenRequested(double tokenRequested) {
        this.tokenRequested = tokenRequested;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public ParkingStatus getStatus() {
        return status;
    }

    public void setStatus(ParkingStatus status) {
        this.status = status;
    }

    public Date getExpirationTime() {
        return expirationTime;
    }

    public void setExpirationTime(Date expirationTime) {
        this.expirationTime = expirationTime;
    }
}
