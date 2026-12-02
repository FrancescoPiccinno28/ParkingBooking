package it.unisalento.pas2425.paymentservice.restcontrollers;

import it.unisalento.pas2425.paymentservice.domain.PaymentConfiguration;
import it.unisalento.pas2425.paymentservice.repositories.PaymentConfigurationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/payment/configuration")
public class ConfigurationRestController {

    @Autowired
    private  PaymentConfigurationRepository paymentConfigurationRepository;



    @GetMapping("/getPercentage")
    public ResponseEntity<?> getPercentage() {
        Optional<PaymentConfiguration> optionalPaymentConfiguration = paymentConfigurationRepository.findById("paymentConfiguration");
        PaymentConfiguration paymentConfiguration;
        if(optionalPaymentConfiguration.isEmpty()){
            //se non esiste lo inizializziamo
            paymentConfiguration = new PaymentConfiguration();
            paymentConfiguration.setAdminPercentage(0.2);
            paymentConfigurationRepository.save(paymentConfiguration);
        }else{
            paymentConfiguration = optionalPaymentConfiguration.get();
        }

        double percentage = paymentConfiguration.getAdminPercentage();

        return ResponseEntity.ok(percentage*100 + "%");
    }


    @PatchMapping("/setPercentage")
    public ResponseEntity<?> setPercentage(@RequestParam double percentage){

        if(percentage < 0 || percentage > 1){
            return ResponseEntity.badRequest().body("Percentage must be between 0 and 1");
        }

        Optional<PaymentConfiguration> optionalPaymentConfiguration = paymentConfigurationRepository.findById("paymentConfiguration");

        PaymentConfiguration paymentConfiguration;
        if(optionalPaymentConfiguration.isEmpty()){
            paymentConfiguration = new PaymentConfiguration();
        }else{
            paymentConfiguration = optionalPaymentConfiguration.get();
        }
        paymentConfiguration.setAdminPercentage(percentage);
        paymentConfigurationRepository.save(paymentConfiguration);

        return ResponseEntity.ok("Percentage set to " + percentage*100 + "%");
    }
}
