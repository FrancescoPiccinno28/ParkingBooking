package it.unisalento.pas2425.paymentservice.domain;

import jakarta.persistence.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "paymentConfiguration")
public class PaymentConfiguration {

    @Id
    private String id="paymentConfiguration";

    private double adminPercentage;

    public double getAdminPercentage() {
        return adminPercentage;
    }

    public void setAdminPercentage(double adminPercentage) {
        this.adminPercentage = adminPercentage;
    }
}
