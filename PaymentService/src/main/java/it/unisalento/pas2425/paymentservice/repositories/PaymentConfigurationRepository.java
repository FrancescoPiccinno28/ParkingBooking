package it.unisalento.pas2425.paymentservice.repositories;

import it.unisalento.pas2425.paymentservice.domain.PaymentConfiguration;
import it.unisalento.pas2425.paymentservice.domain.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentConfigurationRepository extends MongoRepository<PaymentConfiguration, String> {

}