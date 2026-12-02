package it.unisalento.pas2425.bookingservice.dto.reportDto;

public class HourlyBookingReport {
    private int hour;
    private long count;
    private double totalTokenUsed;

    public HourlyBookingReport(int hour, long count, double totalTokenUsed) {
        this.hour = hour;
        this.count = count;
        this.totalTokenUsed = totalTokenUsed;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public double getTotalTokenUsed() {
        return totalTokenUsed;
    }

    public void setTotalTokenUsed(double totalTokenUsed) {
        this.totalTokenUsed = totalTokenUsed;
    }
}
