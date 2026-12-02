package it.unisalento.pas2425.parkingservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
//mando indietro il codice 409, errore di conflitto
@ResponseStatus(code = HttpStatus.CONFLICT)
public class ParkingExistsException extends Exception{
}
