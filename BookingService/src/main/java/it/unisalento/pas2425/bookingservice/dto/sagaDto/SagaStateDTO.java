package it.unisalento.pas2425.bookingservice.dto.sagaDto;

import it.unisalento.pas2425.bookingservice.domain.SagaStatus;
import org.springframework.data.annotation.Id;

import java.util.Date;

public class SagaStateDTO {

    @Id // Campo ID del documento MongoDB
    private String id;

    private String buyerId;
    private String sellerId;
    private String parkingId;

    // Stato business della prenotazione (es: PENDING, CONFIRMED, CANCELLED, FAILED)
    private SagaStatus status;
    // O Instant/LocalDateTime

    private Date updatedAt;

    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getParkingId() {
        return parkingId;
    }

    public void setParkingId(String parkingId) {
        this.parkingId = parkingId;
    }



    public SagaStatus getStatus() {
        return status;
    }

    public void setStatus(SagaStatus status) {
        this.status = status;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
