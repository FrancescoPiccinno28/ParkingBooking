package it.unisalento.pas2425.bookingservice.domain;

import javax.swing.text.html.Option;
import java.util.*;

public class Reservation {

    private String id;

    private String buyerId;

    private String parkingId;

    private Double tokenUsed;

    private Date createdAt;

    private Date startTime;

    private String sagaId;

    private String transactionId;

    private Double latitude;

    private Double longitude;




    public Double getTokenUsed() {
        return tokenUsed;
    }

    public void setTokenUsed(Double tokenUsed) {
        this.tokenUsed = tokenUsed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }


    public String getParkingId() {
        return parkingId;
    }

    public void setParkingId(String parkingId) {
        this.parkingId = parkingId;
    }



    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date endTime) {
        this.startTime = startTime;
    }

    public String getSagaId() {
        return sagaId;
    }

    public void setSagaId(String sagaId) {
        this.sagaId = sagaId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
