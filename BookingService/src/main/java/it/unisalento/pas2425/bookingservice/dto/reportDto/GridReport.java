package it.unisalento.pas2425.bookingservice.dto.reportDto;


public class GridReport {


    private double latitude;
    private double longitude;
    private long reservationCount;
    private double totalTokens;


    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public long getReservationCount() { return reservationCount; }
    public void setReservationCount(long reservationCount) { this.reservationCount = reservationCount; }

    public double getTotalTokens() { return totalTokens; }
    public void setTotalTokens(double totalTokens) { this.totalTokens = totalTokens; }
}